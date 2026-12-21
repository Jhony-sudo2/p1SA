package com.sa.elecciones.elections.infrastructure.storage;

import com.sa.elecciones.elections.application.exception.FileStorageUnavailableException;
import com.sa.elecciones.elections.application.exception.StoredFileNotFoundException;
import com.sa.elecciones.elections.application.model.StoredFileData;
import com.sa.elecciones.elections.application.model.UploadedFile;
import com.sa.elecciones.elections.application.port.out.IFileStorage;
import com.sa.elecciones.elections.features.downloadfile.application.port.out.IDownloadFileStorage;
import io.minio.BucketExistsArgs;
import io.minio.CopyObjectArgs;
import io.minio.CopySource;
import io.minio.GetObjectArgs;
import io.minio.GetObjectResponse;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import io.minio.StatObjectArgs;
import io.minio.StatObjectResponse;
import io.minio.errors.ErrorResponseException;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Locale;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(prefix = "storage", name = "provider", havingValue = "minio", matchIfMissing = true)
public class MinioFileStorageAdapter implements IFileStorage, IDownloadFileStorage {
  private final MinioClient minioClient;
  private final String publicBucket;
  private final String privateBucket;
  private final String accessKey;
  private final String secretKey;

  public MinioFileStorageAdapter(
      MinioClient minioClient,
      @Value("${storage.minio.public-bucket:elections-public}") String publicBucket,
      @Value("${storage.minio.private-bucket:elections-private}") String privateBucket,
      @Value("${storage.minio.access-key:}") String accessKey,
      @Value("${storage.minio.secret-key:}") String secretKey) {
    this.minioClient = minioClient;
    this.publicBucket = publicBucket;
    this.privateBucket = privateBucket;
    this.accessKey = accessKey;
    this.secretKey = secretKey;
  }

  @Override
  public String store(String folder, UploadedFile file, boolean publiclyReadable) {
    if (file == null || file.content() == null || file.content().length == 0) {
      throw new FileStorageUnavailableException("File content is required");
    }
    requireCredentials();
    String objectName = objectName(folder, file.fileName());
    String bucket = publiclyReadable ? publicBucket : privateBucket;
    byte[] content = file.content();
    try {
      ensureBucket(bucket);
      minioClient.putObject(
          PutObjectArgs.builder()
              .bucket(bucket)
              .object(objectName)
              .stream(new ByteArrayInputStream(content), content.length, -1)
              .contentType(normalizeContentType(file.contentType()))
              .build());
      return objectName;
    } catch (Exception exception) {
      throw new FileStorageUnavailableException("Could not store file in MinIO", exception);
    }
  }

  @Override
  public void delete(String fileId) {
    requireCredentials();
    String objectName = normalizeFileId(fileId);
    try {
      ensureBucket(publicBucket);
      ensureBucket(privateBucket);
      minioClient.removeObject(
          RemoveObjectArgs.builder().bucket(publicBucket).object(objectName).build());
      minioClient.removeObject(
          RemoveObjectArgs.builder().bucket(privateBucket).object(objectName).build());
    } catch (Exception exception) {
      throw new FileStorageUnavailableException("Could not delete file from MinIO", exception);
    }
  }

  @Override
  public void makePublic(String fileId) {
    requireCredentials();
    String objectName = normalizeFileId(fileId);
    try {
      ensureBucket(publicBucket);
      ensureBucket(privateBucket);
      if (objectExists(publicBucket, objectName)) {
        return;
      }
      if (!objectExists(privateBucket, objectName)) {
        throw new StoredFileNotFoundException(fileId);
      }
      minioClient.copyObject(
          CopyObjectArgs.builder()
              .bucket(publicBucket)
              .object(objectName)
              .source(CopySource.builder().bucket(privateBucket).object(objectName).build())
              .build());
      minioClient.removeObject(
          RemoveObjectArgs.builder().bucket(privateBucket).object(objectName).build());
    } catch (StoredFileNotFoundException exception) {
      throw exception;
    } catch (Exception exception) {
      throw new FileStorageUnavailableException("Could not publish file in MinIO", exception);
    }
  }

  @Override
  public StoredFileData read(String fileId) {
    String objectName = normalizeFileId(fileId);
    try {
      return readFromBucket(publicBucket, objectName);
    } catch (StoredFileNotFoundException exception) {
      return readFromBucket(privateBucket, objectName);
    }
  }

  @Override
  public StoredFileData readPublic(String fileId) {
    String objectName = normalizeFileId(fileId);
    return readFromBucket(publicBucket, objectName);
  }

  private StoredFileData readFromBucket(String bucket, String objectName) {
    requireCredentials();
    try {
      ensureBucket(bucket);
      StatObjectResponse metadata = minioClient.statObject(
          StatObjectArgs.builder().bucket(bucket).object(objectName).build());
      try (GetObjectResponse stream = minioClient.getObject(
          GetObjectArgs.builder().bucket(bucket).object(objectName).build())) {
        return new StoredFileData(
            fileName(objectName), normalizeContentType(metadata.contentType()), stream.readAllBytes());
      }
    } catch (Exception exception) {
      if (isMissingObject(exception)) {
        throw new StoredFileNotFoundException(objectName);
      }
      throw new FileStorageUnavailableException("Could not read file from MinIO", exception);
    }
  }

  private boolean objectExists(String bucket, String objectName) throws Exception {
    try {
      minioClient.statObject(
          StatObjectArgs.builder().bucket(bucket).object(objectName).build());
      return true;
    } catch (ErrorResponseException exception) {
      if (isMissingObject(exception)) {
        return false;
      }
      throw exception;
    }
  }

  private void ensureBucket(String bucket) throws Exception {
    if (!minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucket).build())) {
      minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucket).build());
    }
  }

  private String objectName(String folder, String originalFileName) {
    if (folder == null || folder.isBlank()) {
      throw new FileStorageUnavailableException("File folder is required");
    }
    Path relativeFolder = Path.of(folder).normalize();
    if (relativeFolder.isAbsolute() || relativeFolder.startsWith("..")) {
      throw new FileStorageUnavailableException("File folder must stay inside storage");
    }
    String normalizedFolder = relativeFolder.toString().replace('\\', '/');
    if (!normalizedFolder.matches("[A-Za-z0-9/_-]+")) {
      throw new FileStorageUnavailableException("File folder is invalid");
    }
    return normalizedFolder + "/" + UUID.randomUUID() + extension(originalFileName);
  }

  private String normalizeFileId(String fileId) {
    if (fileId == null || fileId.isBlank()) {
      throw new FileStorageUnavailableException("File identifier is required");
    }
    Path relativePath;
    try {
      relativePath = Path.of(fileId).normalize();
    } catch (RuntimeException exception) {
      throw new FileStorageUnavailableException("File identifier is invalid", exception);
    }
    if (relativePath.isAbsolute() || relativePath.startsWith("..")) {
      throw new FileStorageUnavailableException("File identifier is invalid");
    }
    String normalizedFileId = relativePath.toString().replace('\\', '/');
    if (!normalizedFileId.matches("[A-Za-z0-9/_-]+\\.[A-Za-z0-9]{1,8}")) {
      throw new FileStorageUnavailableException("File identifier is invalid");
    }
    return normalizedFileId;
  }

  private boolean isMissingObject(Exception exception) {
    if (!(exception instanceof ErrorResponseException errorResponseException)) {
      return false;
    }
    String errorCode = errorResponseException.errorResponse().code();
    return "NoSuchKey".equals(errorCode) || "NoSuchObject".equals(errorCode);
  }

  private void requireCredentials() {
    if (accessKey.isBlank() || secretKey.isBlank()) {
      throw new FileStorageUnavailableException("MinIO credentials are not configured");
    }
  }

  private String normalizeContentType(String contentType) {
    return contentType == null || contentType.isBlank()
        ? "application/octet-stream"
        : contentType;
  }

  private String fileName(String objectName) {
    int separator = objectName.lastIndexOf('/');
    return separator < 0 ? objectName : objectName.substring(separator + 1);
  }

  private String extension(String fileName) {
    if (fileName == null) {
      return "";
    }
    int extensionPosition = fileName.lastIndexOf('.');
    if (extensionPosition < 0 || extensionPosition == fileName.length() - 1) {
      return "";
    }
    String extension = fileName.substring(extensionPosition).toLowerCase(Locale.ROOT);
    return extension.matches("\\.[a-z0-9]{1,8}") ? extension : "";
  }
}

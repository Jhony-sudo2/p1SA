package com.sa.elecciones.elections.infrastructure.storage;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.cloud.storage.Acl;
import com.google.cloud.storage.Blob;
import com.google.cloud.storage.BlobInfo;
import com.google.cloud.storage.Storage;
import com.google.cloud.storage.StorageOptions;
import com.sa.elecciones.elections.application.exception.FileStorageUnavailableException;
import com.sa.elecciones.elections.application.model.UploadedFile;
import com.sa.elecciones.elections.application.port.out.IFileStorage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class GoogleCloudStorageAdapter implements IFileStorage {
  private final String projectId;
  private final String bucketName;
  private final String credentialsJson;
  private volatile Storage storage;

  public GoogleCloudStorageAdapter(
      @Value("${storage.google-cloud.project-id:}") String projectId,
      @Value("${storage.google-cloud.bucket-name:}") String bucketName,
      @Value("${storage.google-cloud.credentials-json:}") String credentialsJson) {
    this.projectId = projectId;
    this.bucketName = bucketName;
    this.credentialsJson = credentialsJson;
  }

  @Override
  public String store(String folder, UploadedFile file, boolean publiclyReadable) {
    Storage client = storage();
    String objectName = folder + "/" + UUID.randomUUID() + extension(file.fileName());
    BlobInfo blobInfo = BlobInfo.newBuilder(bucketName, objectName)
        .setContentType(file.contentType())
        .build();
    try {
      if (publiclyReadable) {
        client.create(blobInfo, file.content(),
            Storage.BlobTargetOption.predefinedAcl(Storage.PredefinedAcl.PUBLIC_READ));
      } else {
        client.create(blobInfo, file.content());
      }
      return objectName;
    } catch (RuntimeException exception) {
      throw new FileStorageUnavailableException("Could not store file in Google Cloud Storage", exception);
    }
  }

  @Override
  public void delete(String fileId) {
    try {
      storage().delete(bucketName, fileId);
    } catch (RuntimeException exception) {
      throw new FileStorageUnavailableException("Could not delete file from Google Cloud Storage", exception);
    }
  }

  @Override
  public void makePublic(String fileId) {
    try {
      Blob blob = storage().get(bucketName, fileId);
      if (blob == null) {
        throw new FileStorageUnavailableException("Stored file was not found: " + fileId);
      }
      blob.createAcl(Acl.of(Acl.User.ofAllUsers(), Acl.Role.READER));
    } catch (RuntimeException exception) {
      throw new FileStorageUnavailableException("Could not publish media in Google Cloud Storage", exception);
    }
  }

  private Storage storage() {
    if (projectId.isBlank() || bucketName.isBlank() || credentialsJson.isBlank()) {
      throw new FileStorageUnavailableException(
          "Google Cloud Storage is not configured; set project-id, bucket-name and credentials-json in application.yaml");
    }
    Storage current = storage;
    if (current != null) {
      return current;
    }
    synchronized (this) {
      if (storage == null) {
        try {
          GoogleCredentials credentials = GoogleCredentials.fromStream(
              new ByteArrayInputStream(credentialsJson.getBytes(StandardCharsets.UTF_8)))
              .createScoped("https://www.googleapis.com/auth/devstorage.read_write");
          storage = StorageOptions.newBuilder().setProjectId(projectId).setCredentials(credentials)
              .build().getService();
        } catch (IOException exception) {
          throw new FileStorageUnavailableException("Google Cloud Storage credentials are invalid", exception);
        }
      }
    }
    return storage;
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

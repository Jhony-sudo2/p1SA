package com.sa.elecciones.elections.infrastructure.storage;

import com.sa.elecciones.elections.application.exception.FileStorageUnavailableException;
import com.sa.elecciones.elections.application.exception.StoredFileNotFoundException;
import com.sa.elecciones.elections.application.model.StoredFileData;
import com.sa.elecciones.elections.application.model.UploadedFile;
import com.sa.elecciones.elections.application.port.out.IFileStorage;
import com.sa.elecciones.elections.features.downloadfile.application.port.out.IDownloadFileStorage;
import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.Locale;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(prefix = "storage", name = "provider", havingValue = "local")
public class LocalFileStorageAdapter implements IFileStorage, IDownloadFileStorage {
  private final Path rootDirectory;
  private final Path privateDirectory;
  private final Path publicDirectory;

  public LocalFileStorageAdapter(
      @Value("${storage.local.directory:./uploads}") String rootDirectory) {
    this.rootDirectory = Path.of(rootDirectory).toAbsolutePath().normalize();
    this.privateDirectory = this.rootDirectory.resolve("private").normalize();
    this.publicDirectory = this.rootDirectory.resolve("public").normalize();
    try {
      Files.createDirectories(this.privateDirectory);
      Files.createDirectories(this.publicDirectory);
    } catch (IOException exception) {
      throw new FileStorageUnavailableException(
          "Could not initialize local file storage at " + this.rootDirectory, exception);
    }
  }

  @Override
  public String store(String folder, UploadedFile file, boolean publiclyReadable) {
    if (file == null || file.content() == null || file.content().length == 0) {
      throw new FileStorageUnavailableException("File content is required");
    }
    Path relativePath = relativeFilePath(folder, file.fileName());
    Path destination = resolve(
        publiclyReadable ? publicDirectory : privateDirectory, toFileId(relativePath));
    try {
      Files.createDirectories(destination.getParent());
      Files.write(destination, file.content(), StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE);
      return toFileId(relativePath);
    } catch (IOException exception) {
      throw new FileStorageUnavailableException("Could not store file on the local server", exception);
    }
  }

  @Override
  public void delete(String fileId) {
    Path privatePath = resolve(privateDirectory, fileId);
    Path publicPath = resolve(publicDirectory, fileId);
    try {
      Files.deleteIfExists(privatePath);
      Files.deleteIfExists(publicPath);
    } catch (IOException exception) {
      throw new FileStorageUnavailableException("Could not delete file from the local server", exception);
    }
  }

  @Override
  public void makePublic(String fileId) {
    Path privatePath = resolve(privateDirectory, fileId);
    Path publicPath = resolve(publicDirectory, fileId);
    if (Files.exists(publicPath)) {
      return;
    }
    if (!Files.isRegularFile(privatePath)) {
      throw new StoredFileNotFoundException(fileId);
    }
    try {
      Files.createDirectories(publicPath.getParent());
      try {
        Files.move(privatePath, publicPath, StandardCopyOption.ATOMIC_MOVE);
      } catch (AtomicMoveNotSupportedException exception) {
        Files.move(privatePath, publicPath);
      }
    } catch (IOException exception) {
      throw new FileStorageUnavailableException("Could not publish file on the local server", exception);
    }
  }

  @Override
  public StoredFileData read(String fileId) {
    Path publicPath = resolve(publicDirectory, fileId);
    Path privatePath = resolve(privateDirectory, fileId);
    if (Files.isRegularFile(publicPath)) {
      return readFile(publicPath, fileId);
    }
    if (Files.isRegularFile(privatePath)) {
      return readFile(privatePath, fileId);
    }
    throw new StoredFileNotFoundException(fileId);
  }

  @Override
  public StoredFileData readPublic(String fileId) {
    Path publicPath = resolve(publicDirectory, fileId);
    if (!Files.isRegularFile(publicPath)) {
      throw new StoredFileNotFoundException(fileId);
    }
    return readFile(publicPath, fileId);
  }

  private StoredFileData readFile(Path filePath, String fileId) {
    try {
      String contentType = Files.probeContentType(filePath);
      if (contentType == null || contentType.isBlank()) {
        contentType = "application/octet-stream";
      }
      return new StoredFileData(filePath.getFileName().toString(), contentType, Files.readAllBytes(filePath));
    } catch (IOException exception) {
      throw new FileStorageUnavailableException("Could not read file from local storage: " + fileId, exception);
    }
  }

  private Path relativeFilePath(String folder, String fileName) {
    if (folder == null || folder.isBlank()) {
      throw new FileStorageUnavailableException("File folder is required");
    }
    Path relativeFolder;
    try {
      relativeFolder = Path.of(folder).normalize();
    } catch (RuntimeException exception) {
      throw new FileStorageUnavailableException("File folder is invalid", exception);
    }
    if (relativeFolder.isAbsolute() || relativeFolder.startsWith("..")) {
      throw new FileStorageUnavailableException("File folder must stay inside local storage");
    }
    return relativeFolder.resolve(UUID.randomUUID() + extension(fileName)).normalize();
  }

  private Path resolve(Path baseDirectory, String fileId) {
    if (fileId == null || fileId.isBlank()) {
      throw new FileStorageUnavailableException("File identifier is required");
    }
    Path relativePath;
    try {
      relativePath = Path.of(fileId).normalize();
    } catch (RuntimeException exception) {
      throw new FileStorageUnavailableException("File identifier is invalid", exception);
    }
    Path resolvedPath = baseDirectory.resolve(relativePath).normalize();
    if (relativePath.isAbsolute() || relativePath.startsWith("..")
        || !resolvedPath.startsWith(baseDirectory)) {
      throw new FileStorageUnavailableException("File identifier is invalid");
    }
    return resolvedPath;
  }

  private String toFileId(Path relativePath) {
    return relativePath.toString().replace('\\', '/');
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

package com.sa.elecciones.elections.application.exception;

public class FileStorageUnavailableException extends RuntimeException {
  public FileStorageUnavailableException(String message) {
    super(message);
  }

  public FileStorageUnavailableException(String message, Throwable cause) {
    super(message, cause);
  }
}

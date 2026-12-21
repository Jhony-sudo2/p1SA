package com.sa.elecciones.elections.application.exception;

public class StoredFileNotFoundException extends RuntimeException {
  public StoredFileNotFoundException(String fileId) {
    super("Stored file was not found: " + fileId);
  }
}

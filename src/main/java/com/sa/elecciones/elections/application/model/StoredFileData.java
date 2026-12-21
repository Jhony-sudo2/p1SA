package com.sa.elecciones.elections.application.model;

public record StoredFileData(String fileName, String contentType, byte[] content) {
  public StoredFileData {
    content = content == null ? null : content.clone();
  }

  @Override
  public byte[] content() {
    return content == null ? null : content.clone();
  }
}

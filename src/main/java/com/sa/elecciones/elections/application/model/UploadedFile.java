package com.sa.elecciones.elections.application.model;

public record UploadedFile(String fileName, String contentType, byte[] content) {
  public UploadedFile {
    content = content == null ? null : content.clone();
  }

  @Override
  public byte[] content() {
    return content == null ? null : content.clone();
  }
}

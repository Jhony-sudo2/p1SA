package com.sa.elecciones.elections.application;

import com.sa.elecciones.elections.application.model.UploadedFile;

public final class ElectionFileRules {
  private ElectionFileRules() {}

  public static void validateImage(UploadedFile file, String label) {
    validate(file, label, 2 * 1024 * 1024, "image/png", "image/jpeg");
    byte[] content = file.content();
    boolean png = content.length >= 8 && content[0] == (byte) 0x89 && content[1] == 0x50
        && content[2] == 0x4e && content[3] == 0x47 && content[4] == 0x0d
        && content[5] == 0x0a && content[6] == 0x1a && content[7] == 0x0a;
    boolean jpeg = content.length >= 3 && content[0] == (byte) 0xff
        && content[1] == (byte) 0xd8 && content[2] == (byte) 0xff;
    if (file.contentType().equalsIgnoreCase("image/png") && !png
        || file.contentType().equalsIgnoreCase("image/jpeg") && !jpeg) {
      throw new IllegalArgumentException(label + " content does not match its declared image type");
    }
  }

  public static void validatePdf(UploadedFile file, String label) {
    validate(file, label, 5 * 1024 * 1024, "application/pdf");
    byte[] content = file.content();
    byte[] pdfSignature = "%PDF-".getBytes(java.nio.charset.StandardCharsets.US_ASCII);
    if (content.length < pdfSignature.length) {
      throw new IllegalArgumentException(label + " is not a valid PDF file");
    }
    for (int index = 0; index < pdfSignature.length; index++) {
      if (content[index] != pdfSignature[index]) {
        throw new IllegalArgumentException(label + " is not a valid PDF file");
      }
    }
  }

  private static void validate(UploadedFile file, String label, int maxBytes, String... types) {
    if (file == null || file.content() == null || file.content().length == 0) {
      throw new IllegalArgumentException(label + " is required");
    }
    if (file.content().length > maxBytes) {
      throw new IllegalArgumentException(label + " exceeds the maximum file size");
    }
    if (file.contentType() == null) {
      throw new IllegalArgumentException(label + " content type is required");
    }
    for (String type : types) {
      if (type.equalsIgnoreCase(file.contentType())) {
        return;
      }
    }
    throw new IllegalArgumentException(label + " has an unsupported content type");
  }
}

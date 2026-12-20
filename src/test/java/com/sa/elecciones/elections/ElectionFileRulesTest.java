package com.sa.elecciones.elections;

import static com.sa.elecciones.elections.ElectionTestFixtures.*;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.sa.elecciones.elections.application.ElectionFileRules;
import com.sa.elecciones.elections.application.model.UploadedFile;
import org.junit.jupiter.api.Test;

class ElectionFileRulesTest {
  @Test
  void acceptsSupportedImageAndPdfSignatures() {
    assertDoesNotThrow(() -> ElectionFileRules.validateImage(png(), "Logo"));
    assertDoesNotThrow(() -> ElectionFileRules.validatePdf(pdf(), "Legal document"));
  }

  @Test
  void rejectsImageWhoseBytesDoNotMatchItsMimeType() {
    UploadedFile falsePng = new UploadedFile("image.png", "image/png", new byte[] {1, 2, 3, 4});

    assertThrows(IllegalArgumentException.class,
        () -> ElectionFileRules.validateImage(falsePng, "Logo"));
  }

  @Test
  void rejectsPdfWhoseSignatureIsInvalid() {
    UploadedFile falsePdf = new UploadedFile("document.pdf", "application/pdf", "NOT A PDF".getBytes());

    assertThrows(IllegalArgumentException.class,
        () -> ElectionFileRules.validatePdf(falsePdf, "Legal document"));
  }

  @Test
  void rejectsImageLargerThanTheConfiguredLimit() {
    UploadedFile oversizedImage = new UploadedFile("large.png", "image/png",
        new byte[2 * 1024 * 1024 + 1]);

    assertThrows(IllegalArgumentException.class,
        () -> ElectionFileRules.validateImage(oversizedImage, "Logo"));
  }
}

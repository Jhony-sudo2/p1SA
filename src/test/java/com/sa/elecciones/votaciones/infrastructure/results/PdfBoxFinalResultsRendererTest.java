package com.sa.elecciones.votaciones.infrastructure.results;

import static com.sa.elecciones.votaciones.VotacionesTestFixtures.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.sa.elecciones.elections.domain.PublicOffice;
import com.sa.elecciones.votaciones.application.model.ElectionResultData;
import com.sa.elecciones.votaciones.application.model.PublishedElectionResultsData;
import java.io.IOException;
import java.util.List;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.junit.jupiter.api.Test;

class PdfBoxFinalResultsRendererTest {
  private final PdfBoxFinalResultsRenderer renderer = new PdfBoxFinalResultsRenderer();

  @Test
  void createsReadablePdfForDefinitiveResults() throws IOException {
    ElectionResultData result = result(PublicOffice.PRESIDENCIA, "NACIONAL", "NACIONAL", "DEFINITIVO");
    PublishedElectionResultsData data = new PublishedElectionResultsData(
        ELECTION_ID, "ELEC-2027", "Elecciones generales 2027", "NACIONAL", "NACIONAL",
        "DEFINITIVO", List.of(result));

    byte[] pdf = renderer.render(data);

    assertTrue(pdf.length > 100);
    assertEquals('%', (char) pdf[0]);
    try (PDDocument document = Loader.loadPDF(pdf)) {
      assertEquals(1, document.getNumberOfPages());
    }
  }
}

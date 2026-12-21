package com.sa.elecciones.votaciones.infrastructure.results;

import com.sa.elecciones.votaciones.application.model.ElectionResultData;
import com.sa.elecciones.votaciones.application.model.ElectionResultDetailData;
import com.sa.elecciones.votaciones.application.model.PublishedElectionResultsData;
import com.sa.elecciones.votaciones.feat.consultfinalresults.application.port.out.IFinalResultsPdfRenderer;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.springframework.stereotype.Component;

@Component
public class PdfBoxFinalResultsRenderer implements IFinalResultsPdfRenderer {
  private static final int LINES_PER_PAGE = 42;

  @Override
  public byte[] render(PublishedElectionResultsData results) {
    List<String> lines = createLines(results);
    try (PDDocument document = new PDDocument(); ByteArrayOutputStream output = new ByteArrayOutputStream()) {
      int pageCount = Math.max(1, (lines.size() + LINES_PER_PAGE - 1) / LINES_PER_PAGE);
      for (int pageNumber = 0; pageNumber < pageCount; pageNumber++) {
        PDPage page = new PDPage(PDRectangle.LETTER);
        document.addPage(page);
        try (PDPageContentStream content = new PDPageContentStream(document, page)) {
          content.beginText();
          content.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 16);
          content.newLineAtOffset(48, 748);
          content.showText("Official election results");
          content.newLineAtOffset(0, -28);
          content.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 10);
          int start = pageNumber * LINES_PER_PAGE;
          int end = Math.min(start + LINES_PER_PAGE, lines.size());
          for (int index = start; index < end; index++) {
            content.showText(toPdfText(lines.get(index)));
            content.newLineAtOffset(0, -15);
          }
          content.endText();
        }
      }
      document.save(output);
      return output.toByteArray();
    } catch (IOException exception) {
      throw new IllegalStateException("Could not generate final results PDF", exception);
    }
  }

  private List<String> createLines(PublishedElectionResultsData results) {
    List<String> lines = new ArrayList<>();
    lines.add("Election: " + results.electionCode() + " - " + results.electionName());
    lines.add("Scope: " + results.scope() + " / " + results.scopeCode());
    lines.add("Publication state: " + results.publicationState());
    lines.add("");
    for (ElectionResultData result : results.results()) {
      lines.add(result.publicOffice() + " - blank votes: " + result.blankVotes()
          + " (" + result.blankPercentage() + "%) - total ballots: " + result.totalVotes());
      for (ElectionResultDetailData detail : result.details()) {
        lines.add("Candidacy " + detail.candidacyId() + ": " + detail.votes()
            + " votes (" + detail.percentage() + "%)");
      }
      lines.add("");
    }
    return lines;
  }

  private String toPdfText(String value) {
    String normalized = Normalizer.normalize(value, Normalizer.Form.NFD)
        .replaceAll("\\p{M}", "");
    return normalized.replaceAll("[^\\x20-\\x7E]", "?");
  }
}

package com.sa.elecciones.votaciones.feat.consultfinalresults.web;

import com.sa.elecciones.votaciones.application.model.PublishedElectionResultsData;
import com.sa.elecciones.votaciones.feat.consultfinalresults.application.ConsultFinalResultsUseCase;
import com.sa.elecciones.votaciones.feat.consultfinalresults.application.ConsultFinalResultsResult;
import com.sa.elecciones.votaciones.feat.consultfinalresults.application.port.out.IFinalResultsPdfRenderer;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.Locale;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Resultados", description = "Consulta pública de resultados definitivos")
public class ConsultFinalResultsEndPoint {
  private final ConsultFinalResultsUseCase useCase;
  private final IFinalResultsPdfRenderer pdfRenderer;

  public ConsultFinalResultsEndPoint(
      ConsultFinalResultsUseCase useCase, IFinalResultsPdfRenderer pdfRenderer) {
    this.useCase = useCase;
    this.pdfRenderer = pdfRenderer;
  }

  @GetMapping("/v1/elections/{electionId}/results/final")
  @Operation(summary = "Consultar resultados definitivos",
      description = "Devuelve JSON o PDF según el encabezado Accept (application/json o application/pdf). "
          + "El parámetro opcional format (JSON o PDF) tiene prioridad sobre Accept.")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Resultados definitivos consultados"),
      @ApiResponse(responseCode = "400", description = "Formato o ámbito inválido"),
      @ApiResponse(responseCode = "404", description = "Los resultados definitivos no están publicados")
  })
  public ResponseEntity<?> handle(
      @PathVariable Long electionId,
      @Parameter(description = "NACIONAL, DEPARTAMENTAL o MUNICIPAL", example = "NACIONAL")
      @RequestParam(defaultValue = "NACIONAL") String scope,
      @Parameter(description = "Código de departamento o municipio", example = "NACIONAL")
      @RequestParam(defaultValue = "NACIONAL") String scopeCode,
      @Parameter(description = "Opcional: JSON o PDF. Si se omite se usa el encabezado Accept", example = "JSON")
      @RequestParam(required = false) String format,
      @Parameter(hidden = true) @RequestHeader(value = HttpHeaders.ACCEPT, required = false) String accept) {
    String normalizedFormat = resolveFormat(format, accept);
    if (!"JSON".equals(normalizedFormat) && !"PDF".equals(normalizedFormat)) {
      throw new IllegalArgumentException("Format must be JSON or PDF");
    }
    ConsultFinalResultsRequest request =
        new ConsultFinalResultsRequest(electionId, scope, scopeCode, format);
    ConsultFinalResultsResult useCaseResult = useCase.execute(Mapper.toQuery(request));
    PublishedElectionResultsData result = useCaseResult.results();
    if ("PDF".equals(normalizedFormat)) {
      byte[] pdf = pdfRenderer.render(result);
      return ResponseEntity.ok()
          .contentType(MediaType.APPLICATION_PDF)
          .header(HttpHeaders.CONTENT_DISPOSITION,
              "attachment; filename=final-results-" + electionId + ".pdf")
          .body(pdf);
    }
    if (!"JSON".equals(normalizedFormat)) {
      throw new IllegalArgumentException("Format must be JSON or PDF");
    }
    return ResponseEntity.ok()
        .contentType(MediaType.APPLICATION_JSON)
        .body(Mapper.toResponse(useCaseResult));
  }

  private static String resolveFormat(String format, String accept) {
    if (format != null && !format.isBlank()) {
      return format.trim().toUpperCase(Locale.ROOT);
    }
    if (accept == null || accept.isBlank()) {
      return "JSON";
    }
    for (MediaType mediaType : MediaType.parseMediaTypes(accept)) {
      if (MediaType.APPLICATION_PDF.includes(mediaType) && !mediaType.isWildcardType()) {
        return "PDF";
      }
      if (MediaType.APPLICATION_JSON.isCompatibleWith(mediaType)) {
        return "JSON";
      }
    }
    throw new IllegalArgumentException("Accept must be application/json or application/pdf");
  }
}

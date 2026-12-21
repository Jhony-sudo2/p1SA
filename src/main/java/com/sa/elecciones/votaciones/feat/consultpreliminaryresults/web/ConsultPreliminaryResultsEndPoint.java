package com.sa.elecciones.votaciones.feat.consultpreliminaryresults.web;

import com.sa.elecciones.votaciones.feat.consultpreliminaryresults.application.ConsultPreliminaryResultsUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Resultados", description = "Consulta pública de resultados preliminares")
public class ConsultPreliminaryResultsEndPoint {
  private final ConsultPreliminaryResultsUseCase useCase;

  public ConsultPreliminaryResultsEndPoint(ConsultPreliminaryResultsUseCase useCase) {
    this.useCase = useCase;
  }

  @GetMapping("/v1/elections/{electionId}/results/preliminary")
  @Operation(summary = "Consultar resultados preliminares")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Resultados publicados"),
      @ApiResponse(responseCode = "404", description = "Los resultados preliminares todavía no están publicados")
  })
  public ConsultPreliminaryResultsResponse handle(
      @PathVariable Long electionId,
      @Parameter(description = "NACIONAL, DEPARTAMENTAL o MUNICIPAL", example = "NACIONAL")
      @RequestParam(defaultValue = "NACIONAL") String scope,
      @Parameter(description = "Código de departamento o municipio; para NACIONAL se usa NACIONAL")
      @RequestParam(defaultValue = "NACIONAL") String scopeCode) {
    ConsultPreliminaryResultsRequest request =
        new ConsultPreliminaryResultsRequest(electionId, scope, scopeCode);
    return Mapper.toResponse(useCase.execute(Mapper.toQuery(request)));
  }
}

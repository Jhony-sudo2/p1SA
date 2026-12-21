package com.sa.elecciones.votaciones.feat.consultparticipation.web;

import com.sa.elecciones.votaciones.feat.consultparticipation.application.ConsultParticipationUseCase;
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
@Tag(name = "Votación", description = "Indicadores públicos de participación electoral")
public class ConsultParticipationEndPoint {
  private final ConsultParticipationUseCase useCase;

  public ConsultParticipationEndPoint(ConsultParticipationUseCase useCase) {
    this.useCase = useCase;
  }

  @GetMapping("/v1/elections/{electionId}/participation")
  @Operation(summary = "Consultar participación agregada",
      description = "Público desde que la elección abre. Sin filtros devuelve datos nacionales, departamentales y municipales.")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Participación consultada"),
      @ApiResponse(responseCode = "404", description = "Elección o territorio no encontrado"),
      @ApiResponse(responseCode = "409", description = "La elección todavía no está abierta")
  })
  public ConsultParticipationResponse handle(
      @PathVariable Long electionId,
      @Parameter(description = "Código de departamento", example = "01")
      @RequestParam(required = false) String departmentCode,
      @Parameter(description = "Código de municipio", example = "0101")
      @RequestParam(required = false) String municipalityCode) {
    ConsultParticipationRequest request =
        new ConsultParticipationRequest(electionId, departmentCode, municipalityCode);
    return Mapper.toResponse(useCase.execute(Mapper.toQuery(request)));
  }
}

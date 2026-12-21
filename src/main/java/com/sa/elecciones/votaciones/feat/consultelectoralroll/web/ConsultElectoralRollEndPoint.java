package com.sa.elecciones.votaciones.feat.consultelectoralroll.web;

import com.sa.elecciones.shared.decorators.RequireRole;
import com.sa.elecciones.votaciones.feat.consultelectoralroll.application.ConsultElectoralRollUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Empadronamiento", description = "Padrón y capacidad de mesas para administración electoral")
public class ConsultElectoralRollEndPoint {
  private final ConsultElectoralRollUseCase useCase;

  public ConsultElectoralRollEndPoint(ConsultElectoralRollUseCase useCase) {
    this.useCase = useCase;
  }

  @GetMapping("/v1/elections/{electionId}/electoral-roll")
  @RequireRole("ROLE_ADMIN")
  @Operation(summary = "Consultar padrón y ocupación de mesas",
      security = @SecurityRequirement(name = "bearerAuth"))
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Padrón y ocupación consultados"),
      @ApiResponse(responseCode = "401", description = "Token ausente o inválido"),
      @ApiResponse(responseCode = "403", description = "Se requiere rol administrador"),
      @ApiResponse(responseCode = "404", description = "Elección no encontrada"),
      @ApiResponse(responseCode = "400", description = "Filtros o paginación inválidos")
  })
  public ConsultElectoralRollResponse handle(
      @PathVariable Long electionId,
      @RequestParam(required = false) String departmentCode,
      @RequestParam(required = false) String municipalityCode,
      @RequestParam(required = false) Long pollingStationId,
      @RequestParam(required = false) Long electoralTableId,
      @Parameter(description = "Página iniciando en cero", example = "0")
      @RequestParam(defaultValue = "0") int page,
      @Parameter(description = "Filas por página, máximo 100", example = "20")
      @RequestParam(defaultValue = "20") int size) {
    ConsultElectoralRollRequest request = new ConsultElectoralRollRequest(
        electionId, departmentCode, municipalityCode, pollingStationId, electoralTableId, page, size);
    return Mapper.toResponse(useCase.execute(Mapper.toQuery(request)));
  }
}

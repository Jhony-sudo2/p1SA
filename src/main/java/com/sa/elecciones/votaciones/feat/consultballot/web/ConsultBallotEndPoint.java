package com.sa.elecciones.votaciones.feat.consultballot.web;

import com.sa.elecciones.shared.errors.InvalidUserException;
import com.sa.elecciones.votaciones.feat.consultballot.application.ConsultBallotUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Votación", description = "Consulta de las opciones de la papeleta personal")
public class ConsultBallotEndPoint {
  private final ConsultBallotUseCase useCase;

  public ConsultBallotEndPoint(ConsultBallotUseCase useCase) {
    this.useCase = useCase;
  }

  @GetMapping("/v1/elections/{electionId}/ballot")
  @Operation(summary = "Consultar la papeleta personal",
      security = @SecurityRequirement(name = "bearerAuth"))
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Papeleta consultada"),
      @ApiResponse(responseCode = "401", description = "Se requiere autenticación"),
      @ApiResponse(responseCode = "404", description = "Elección no encontrada"),
      @ApiResponse(responseCode = "409", description = "Ciudadano no empadronado o papeleta no disponible")
  })
  public ConsultBallotResponse handle(
      @PathVariable Long electionId,
      @Parameter(hidden = true) @RequestAttribute(name = "userId", required = false) Long userId) {
    if (userId == null) {
      throw new InvalidUserException("A user token is required");
    }
    ConsultBallotRequest request = new ConsultBallotRequest(electionId, userId);
    return Mapper.toResponse(useCase.execute(Mapper.toQuery(request)));
  }
}

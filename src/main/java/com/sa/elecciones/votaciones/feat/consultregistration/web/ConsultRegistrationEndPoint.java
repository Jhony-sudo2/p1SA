package com.sa.elecciones.votaciones.feat.consultregistration.web;

import com.sa.elecciones.shared.errors.InvalidUserException;
import com.sa.elecciones.votaciones.feat.consultregistration.application.ConsultRegistrationUseCase;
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
@Tag(name = "Empadronamiento", description = "Consulta del empadronamiento propio")
public class ConsultRegistrationEndPoint {
  private final ConsultRegistrationUseCase useCase;

  public ConsultRegistrationEndPoint(ConsultRegistrationUseCase useCase) {
    this.useCase = useCase;
  }

  @GetMapping("/v1/elections/{electionId}/registration")
  @Operation(summary = "Consultar el empadronamiento propio",
      security = @SecurityRequirement(name = "bearerAuth"))
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Asignación electoral consultada"),
      @ApiResponse(responseCode = "401", description = "Se requiere autenticación"),
      @ApiResponse(responseCode = "404", description = "No existe el empadronamiento")
  })
  public ConsultRegistrationResponse handle(
      @PathVariable Long electionId,
      @Parameter(hidden = true) @RequestAttribute(name = "userId", required = false) Long userId) {
    if (userId == null) {
      throw new InvalidUserException("A user token is required");
    }
    ConsultRegistrationRequest request = new ConsultRegistrationRequest(electionId, userId);
    return Mapper.toResponse(useCase.execute(Mapper.toQuery(request)));
  }
}

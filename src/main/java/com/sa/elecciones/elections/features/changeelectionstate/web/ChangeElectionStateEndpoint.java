package com.sa.elecciones.elections.features.changeelectionstate.web;

import com.sa.elecciones.elections.features.changeelectionstate.application.ChangeElectionStateUseCase;
import com.sa.elecciones.shared.decorators.RequireRole;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Elecciones", description = "Creacion y configuracion de elecciones")
public class ChangeElectionStateEndpoint {
  private final ChangeElectionStateUseCase useCase;

  public ChangeElectionStateEndpoint(ChangeElectionStateUseCase useCase) {
    this.useCase = useCase;
  }

  @PatchMapping("/v1/elections/{code}/state")
  @RequireRole("ROLE_ADMIN")
  @Operation(summary = "Avanzar el estado de una elección",
      description = "El cuerpo debe incluir evaluationDate, la fecha simulada para validar la transicion y registrar el cambio. El cierre y la publicacion requieren Votaciones.",
      security = @SecurityRequirement(name = "bearerAuth"))
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Estado actualizado"),
      @ApiResponse(responseCode = "401", description = "Token ausente o inválido"),
      @ApiResponse(responseCode = "403", description = "Se requiere el rol administrador"),
      @ApiResponse(responseCode = "404", description = "Elección no encontrada"),
      @ApiResponse(responseCode = "409", description = "No se cumplen las condiciones para avanzar el estado"),
      @ApiResponse(responseCode = "503", description = "El módulo Votaciones no está disponible")
  })
  public ChangeElectionStateResponse handle(
      @Parameter(description = "Código de la elección", example = "ELEC-2027")
      @PathVariable String code,
      @Valid @RequestBody ChangeElectionStateRequest request,
      @Parameter(hidden = true)
      @RequestAttribute("userId") Long actorUserId) {
    return Mapper.toResponse(useCase.execute(Mapper.toCommand(code, actorUserId, request)));
  }
}

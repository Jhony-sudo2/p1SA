package com.sa.elecciones.elections.features.createelection.web;

import com.sa.elecciones.elections.features.createelection.application.CreateElectionUseCase;
import com.sa.elecciones.shared.decorators.RequireRole;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Elecciones", description = "Creacion y configuracion de elecciones")
public class CreateElectionEndpoint {
  private final CreateElectionUseCase useCase;

  public CreateElectionEndpoint(CreateElectionUseCase useCase) {
    this.useCase = useCase;
  }

  @PostMapping("/v1/elections")
  @ResponseStatus(HttpStatus.CREATED)
  @RequireRole("ROLE_ADMIN")
  @Operation(summary = "Crear una elección",
      description = "Crea una eleccion en estado CONFIGURACION con su calendario inicial. evaluationDate es la fecha simulada usada para validar el calendario y registrar la creacion.",
      security = @SecurityRequirement(name = "bearerAuth"))
  @ApiResponses({
      @ApiResponse(responseCode = "201", description = "Elección creada"),
      @ApiResponse(responseCode = "400", description = "Solicitud inválida o calendario inconsistente"),
      @ApiResponse(responseCode = "401", description = "Token ausente o inválido"),
      @ApiResponse(responseCode = "403", description = "Se requiere el rol administrador"),
      @ApiResponse(responseCode = "409", description = "El código o el estado de elecciones existentes entra en conflicto")
  })
  public CreateElectionResponse handle(@Valid @RequestBody CreateElectionRequest request) {
    return Mapper.toResponse(useCase.execute(Mapper.toCommand(request)));
  }
}

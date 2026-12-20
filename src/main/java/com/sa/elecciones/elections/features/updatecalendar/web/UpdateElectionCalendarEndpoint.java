package com.sa.elecciones.elections.features.updatecalendar.web;

import com.sa.elecciones.elections.features.updatecalendar.application.UpdateElectionCalendarUseCase;
import com.sa.elecciones.shared.decorators.RequireRole;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Elecciones", description = "Creacion y configuracion de elecciones")
public class UpdateElectionCalendarEndpoint {
  private final UpdateElectionCalendarUseCase useCase;

  public UpdateElectionCalendarEndpoint(UpdateElectionCalendarUseCase useCase) {
    this.useCase = useCase;
  }

  @PutMapping("/v1/elections/{code}/calendar")
  @RequireRole("ROLE_ADMIN")
  @Operation(summary = "Actualizar el calendario electoral",
      description = "Actualiza las fechas mientras la eleccion sigue en CONFIGURACION. evaluationDate, enviado en el cuerpo, se usa para validar el calendario y registrar la actualizacion.",
      security = @SecurityRequirement(name = "bearerAuth"))
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Calendario actualizado"),
      @ApiResponse(responseCode = "400", description = "Calendario inconsistente"),
      @ApiResponse(responseCode = "401", description = "Token ausente o inválido"),
      @ApiResponse(responseCode = "403", description = "Se requiere el rol administrador"),
      @ApiResponse(responseCode = "404", description = "Elección no encontrada"),
      @ApiResponse(responseCode = "409", description = "La elección ya no permite cambios al calendario")
  })
  public UpdateElectionCalendarResponse handle(
      @Parameter(description = "Código de la elección", example = "ELEC-2027")
      @PathVariable String code,
      @Valid @RequestBody UpdateElectionCalendarRequest request) {
    return Mapper.toResponse(useCase.execute(code, Mapper.toCommand(request)));
  }
}

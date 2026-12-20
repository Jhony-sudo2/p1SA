package com.sa.elecciones.elections.features.managepollingstations.web;

import com.sa.elecciones.elections.features.managepollingstations.application.ManagePollingStationsUseCase;
import com.sa.elecciones.shared.decorators.RequireRole;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Centros de votación", description = "Administracion de centros de votacion")
public class ManagePollingStationsEndpoint {
  private final ManagePollingStationsUseCase useCase;

  public ManagePollingStationsEndpoint(ManagePollingStationsUseCase useCase) {
    this.useCase = useCase;
  }

  @GetMapping("/v1/elections/{electionCode}/polling-stations")
  @RequireRole("ROLE_ADMIN")
  @Operation(summary = "Listar centros de votacion de una eleccion",
      security = @SecurityRequirement(name = "bearerAuth"))
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Centros consultados"),
      @ApiResponse(responseCode = "401", description = "Token ausente o invalido"),
      @ApiResponse(responseCode = "403", description = "Se requiere el rol administrador"),
      @ApiResponse(responseCode = "404", description = "Eleccion no encontrada")
  })
  public List<ManagePollingStationsResponse> list(
      @Parameter(description = "Código de la elección", example = "ELEC-2027")
      @PathVariable String electionCode) {
    return Mapper.toListResponse(useCase.list(electionCode));
  }

  @PostMapping("/v1/elections/{electionCode}/polling-stations")
  @RequireRole("ROLE_ADMIN")
  @ResponseStatus(HttpStatus.CREATED)
  @Operation(summary = "Crear un centro de votacion",
      description = "El cuerpo incluye evaluationDate, usada como fecha de registro. Tambien valida que el municipio pertenezca al departamento y que la eleccion este en configuracion.",
      security = @SecurityRequirement(name = "bearerAuth"))
  @ApiResponses({
      @ApiResponse(responseCode = "201", description = "Centro creado"),
      @ApiResponse(responseCode = "400", description = "Datos del centro invalidos"),
      @ApiResponse(responseCode = "401", description = "Token ausente o invalido"),
      @ApiResponse(responseCode = "403", description = "Se requiere el rol administrador"),
      @ApiResponse(responseCode = "404", description = "Eleccion o municipio no encontrado"),
      @ApiResponse(responseCode = "409", description = "Codigo duplicado, municipio incorrecto o eleccion no editable")
  })
  public ManagePollingStationsResponse create(@PathVariable String electionCode,
      @Valid @RequestBody ManagePollingStationsRequest request) {
    return Mapper.toResponse(useCase.create(Mapper.toCommand(electionCode, request)));
  }

  @PutMapping("/v1/polling-stations/{stationId}")
  @RequireRole("ROLE_ADMIN")
  @Operation(summary = "Actualizar un centro de votacion",
      description = "Actualiza los datos del centro mientras la eleccion esta en configuracion. El cuerpo incluye evaluationDate para registrar la fecha de actualizacion.",
      security = @SecurityRequirement(name = "bearerAuth"))
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Centro actualizado"),
      @ApiResponse(responseCode = "400", description = "Datos del centro invalidos"),
      @ApiResponse(responseCode = "401", description = "Token ausente o invalido"),
      @ApiResponse(responseCode = "403", description = "Se requiere el rol administrador"),
      @ApiResponse(responseCode = "404", description = "Centro, eleccion o municipio no encontrado"),
      @ApiResponse(responseCode = "409", description = "Codigo duplicado o el centro es necesario para candidaturas activas")
  })
  public ManagePollingStationsResponse update(
      @Parameter(description = "ID del centro", example = "8") @PathVariable Long stationId,
      @Valid @RequestBody ManagePollingStationsRequest request) {
    return Mapper.toResponse(useCase.update(stationId, Mapper.toCommand(null, request)));
  }

  @DeleteMapping("/v1/polling-stations/{stationId}")
  @RequireRole("ROLE_ADMIN")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  @Operation(summary = "Eliminar un centro de votación",
      description = "El centro solo puede eliminarse si no tiene mesas y no es el último centro requerido para candidaturas municipales.",
      security = @SecurityRequirement(name = "bearerAuth"))
  @ApiResponses({
      @ApiResponse(responseCode = "204", description = "Centro eliminado"),
      @ApiResponse(responseCode = "401", description = "Token ausente o inválido"),
      @ApiResponse(responseCode = "403", description = "Se requiere el rol administrador"),
      @ApiResponse(responseCode = "404", description = "Centro o elección no encontrado"),
      @ApiResponse(responseCode = "409", description = "El centro tiene mesas o es necesario para candidaturas activas")
  })
  public void delete(@Parameter(description = "ID del centro", example = "8") @PathVariable Long stationId) {
    useCase.delete(stationId);
  }
}

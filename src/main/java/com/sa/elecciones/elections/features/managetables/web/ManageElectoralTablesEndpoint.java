package com.sa.elecciones.elections.features.managetables.web;

import com.sa.elecciones.elections.features.managetables.application.ManageElectoralTablesUseCase;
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
@Tag(name = "Mesas electorales", description = "Administracion de mesas electorales")
public class ManageElectoralTablesEndpoint {
  private final ManageElectoralTablesUseCase useCase;

  public ManageElectoralTablesEndpoint(ManageElectoralTablesUseCase useCase) {
    this.useCase = useCase;
  }

  @GetMapping("/v1/polling-stations/{stationId}/tables")
  @RequireRole("ROLE_ADMIN")
  @Operation(summary = "Listar mesas de un centro", security = @SecurityRequirement(name = "bearerAuth"))
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Mesas consultadas"),
      @ApiResponse(responseCode = "401", description = "Token ausente o invalido"),
      @ApiResponse(responseCode = "403", description = "Se requiere el rol administrador"),
      @ApiResponse(responseCode = "404", description = "Centro no encontrado")
  })
  public List<ManageElectoralTablesResponse> list(
      @Parameter(description = "ID del centro de votación", example = "8") @PathVariable Long stationId) {
    return Mapper.toListResponse(useCase.list(stationId));
  }

  @PostMapping("/v1/polling-stations/{stationId}/tables")
  @RequireRole("ROLE_ADMIN")
  @ResponseStatus(HttpStatus.CREATED)
  @Operation(summary = "Crear una mesa electoral",
      description = "El cuerpo incluye evaluationDate para registrar la fecha de creacion. La mesa requiere capacidad positiva y una eleccion en configuracion.",
      security = @SecurityRequirement(name = "bearerAuth"))
  @ApiResponses({
      @ApiResponse(responseCode = "201", description = "Mesa creada"),
      @ApiResponse(responseCode = "400", description = "Codigo o capacidad invalidos"),
      @ApiResponse(responseCode = "401", description = "Token ausente o invalido"),
      @ApiResponse(responseCode = "403", description = "Se requiere el rol administrador"),
      @ApiResponse(responseCode = "404", description = "Centro no encontrado"),
      @ApiResponse(responseCode = "409", description = "Codigo duplicado o eleccion no editable")
  })
  public ManageElectoralTablesResponse create(@PathVariable Long stationId,
      @Valid @RequestBody ManageElectoralTablesRequest request) {
    return Mapper.toResponse(useCase.create(stationId, Mapper.toCommand(request)));
  }

  @PutMapping("/v1/electoral-tables/{tableId}")
  @RequireRole("ROLE_ADMIN")
  @Operation(summary = "Actualizar una mesa electoral",
      description = "El cuerpo incluye evaluationDate para registrar la fecha de actualizacion.",
      security = @SecurityRequirement(name = "bearerAuth"))
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Mesa actualizada"),
      @ApiResponse(responseCode = "400", description = "Codigo o capacidad invalidos"),
      @ApiResponse(responseCode = "401", description = "Token ausente o invalido"),
      @ApiResponse(responseCode = "403", description = "Se requiere el rol administrador"),
      @ApiResponse(responseCode = "404", description = "Mesa o centro no encontrado"),
      @ApiResponse(responseCode = "409", description = "Codigo duplicado o eleccion no editable")
  })
  public ManageElectoralTablesResponse update(
      @Parameter(description = "ID de la mesa", example = "21") @PathVariable Long tableId,
      @Valid @RequestBody ManageElectoralTablesRequest request) {
    return Mapper.toResponse(useCase.update(tableId, Mapper.toCommand(request)));
  }

  @DeleteMapping("/v1/electoral-tables/{tableId}")
  @RequireRole("ROLE_ADMIN")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  @Operation(summary = "Eliminar una mesa electoral", security = @SecurityRequirement(name = "bearerAuth"))
  @ApiResponses({
      @ApiResponse(responseCode = "204", description = "Mesa eliminada"),
      @ApiResponse(responseCode = "401", description = "Token ausente o inválido"),
      @ApiResponse(responseCode = "403", description = "Se requiere el rol administrador"),
      @ApiResponse(responseCode = "404", description = "Mesa no encontrada"),
      @ApiResponse(responseCode = "409", description = "La elección no permite cambios")
  })
  public void delete(@Parameter(description = "ID de la mesa", example = "21") @PathVariable Long tableId) {
    useCase.delete(tableId);
  }
}

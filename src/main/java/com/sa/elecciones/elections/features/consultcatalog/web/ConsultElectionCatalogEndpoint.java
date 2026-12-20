package com.sa.elecciones.elections.features.consultcatalog.web;

import com.sa.elecciones.elections.features.consultcatalog.application.ConsultElectionCatalogUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Catálogo electoral", description = "Consulta pública y filtrada de partidos y candidaturas")
public class ConsultElectionCatalogEndpoint {
  private final ConsultElectionCatalogUseCase useCase;

  public ConsultElectionCatalogEndpoint(ConsultElectionCatalogUseCase useCase) {
    this.useCase = useCase;
  }

  @GetMapping("/v1/elections/{code}/catalog")
  @Operation(summary = "Consultar el catálogo electoral",
      description = "Público. Devuelve partidos y candidaturas paginados. Sin token muestra los registros aprobados; con Bearer JWT opcional se aplican permisos de propietario o revisor.")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Catálogo consultado"),
      @ApiResponse(responseCode = "400", description = "Filtro, estado, cargo o paginación inválidos"),
      @ApiResponse(responseCode = "401", description = "El token opcional enviado es inválido"),
      @ApiResponse(responseCode = "404", description = "Elección no encontrada")
  })
  public ConsultElectionCatalogResponse handle(@PathVariable String code,
      @Parameter(description = "Estado de las solicitudes", example = "APROBADO")
      @RequestParam(required = false) String state,
      @Parameter(description = "Cargo público", example = "ALCALDIA")
      @RequestParam(required = false) String office,
      @Parameter(description = "Código de municipio", example = "0101")
      @RequestParam(required = false) String municipalityCode,
      @Parameter(description = "Número de página empezando desde cero", example = "0")
      @RequestParam(defaultValue = "0") int page,
      @Parameter(description = "Elementos por página; máximo 100", example = "20")
      @RequestParam(defaultValue = "20") int size,
      @Parameter(hidden = true)
      @RequestAttribute(value = "userId", required = false) Long userId,
      @Parameter(hidden = true)
      @RequestAttribute(value = "roles", required = false) List<String> roles) {
    ConsultElectionCatalogRequest request = new ConsultElectionCatalogRequest(code, state, office,
        municipalityCode, page, size, userId, roles);
    return Mapper.toResponse(useCase.execute(Mapper.toQuery(request)));
  }
}

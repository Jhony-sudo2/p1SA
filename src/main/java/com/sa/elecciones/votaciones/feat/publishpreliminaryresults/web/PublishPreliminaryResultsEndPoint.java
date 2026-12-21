package com.sa.elecciones.votaciones.feat.publishpreliminaryresults.web;

import com.sa.elecciones.shared.decorators.RequireRole;
import com.sa.elecciones.votaciones.feat.publishpreliminaryresults.application.PublishPreliminaryResultsUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/elections/{electionId}/results/preliminary")
@Tag(name = "Resultados", description = "Publicación y consulta de resultados electorales")
public class PublishPreliminaryResultsEndPoint {
  private final PublishPreliminaryResultsUseCase useCase;

  public PublishPreliminaryResultsEndPoint(PublishPreliminaryResultsUseCase useCase) {
    this.useCase = useCase;
  }

  @PostMapping("/publication")
  @RequireRole("ROLE_ADMIN")
  @Operation(summary = "Publicar resultados preliminares",
      description = "El cuerpo incluye publicationDate para la simulación de fecha.",
      security = @SecurityRequirement(name = "bearerAuth"))
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Resultados preliminares publicados"),
      @ApiResponse(responseCode = "401", description = "Token ausente o inválido"),
      @ApiResponse(responseCode = "403", description = "Se requiere rol administrador"),
      @ApiResponse(responseCode = "404", description = "Elección no encontrada"),
      @ApiResponse(responseCode = "409", description = "Resultados no disponibles para publicar")
  })
  public PublishPreliminaryResultsResponse handle(
      @PathVariable Long electionId,
      @Valid @RequestBody PublishPreliminaryResultsRequest request) {
    return Mapper.toResponse(useCase.execute(Mapper.toCommand(electionId, request)));
  }
}

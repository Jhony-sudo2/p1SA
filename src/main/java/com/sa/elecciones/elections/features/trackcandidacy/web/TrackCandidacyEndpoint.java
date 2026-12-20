package com.sa.elecciones.elections.features.trackcandidacy.web;

import com.sa.elecciones.elections.features.trackcandidacy.application.TrackCandidacyUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Candidaturas", description = "Seguimiento de solicitudes de candidaturas")
public class TrackCandidacyEndpoint {
  private final TrackCandidacyUseCase useCase;

  public TrackCandidacyEndpoint(TrackCandidacyUseCase useCase) {
    this.useCase = useCase;
  }

  @GetMapping("/v1/candidacies/mine")
  @Operation(summary = "Consultar mis candidaturas",
      description = "Devuelve las candidaturas registradas por el representante y su historial de revisión.",
      security = @SecurityRequirement(name = "bearerAuth"))
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Solicitudes consultadas"),
      @ApiResponse(responseCode = "401", description = "Token ausente o inválido")
  })
  public List<TrackCandidacyResponse> handle(
      @Parameter(hidden = true) @RequestAttribute("userId") Long representativeId) {
    TrackCandidacyRequest request = Mapper.toRequest(representativeId);
    return Mapper.toResponse(useCase.execute(request.representativeId()));
  }
}

package com.sa.elecciones.elections.features.trackparty.web;

import com.sa.elecciones.elections.features.trackparty.application.TrackPartyUseCase;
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
@Tag(name = "Partidos", description = "Seguimiento de solicitudes de partidos políticos")
public class TrackPartyEndpoint {
  private final TrackPartyUseCase useCase;

  public TrackPartyEndpoint(TrackPartyUseCase useCase) {
    this.useCase = useCase;
  }

  @GetMapping("/v1/parties/mine")
  @Operation(summary = "Consultar mis partidos",
      description = "Devuelve los partidos registrados por el representante junto con el historial de revisión.",
      security = @SecurityRequirement(name = "bearerAuth"))
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Solicitudes consultadas"),
      @ApiResponse(responseCode = "401", description = "Token ausente o inválido")
  })
  public List<TrackPartyResponse> handle(
      @Parameter(hidden = true) @RequestAttribute("userId") Long representativeId) {
    TrackPartyRequest request = Mapper.toRequest(representativeId);
    return Mapper.toResponse(useCase.execute(request.representativeId()));
  }
}

package com.sa.elecciones.elections.features.reviewparty.web;

import com.sa.elecciones.elections.domain.ReviewDecision;
import com.sa.elecciones.elections.features.reviewparty.application.ReviewPartyUseCase;
import com.sa.elecciones.shared.decorators.RequireRole;
import jakarta.validation.constraints.NotNull;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Partidos", description = "Revision de partidos")
public class ReviewPartyEndpoint {
  private final ReviewPartyUseCase useCase;

  public ReviewPartyEndpoint(ReviewPartyUseCase useCase) {
    this.useCase = useCase;
  }

  @PostMapping("/v1/parties/{partyId}/review")
  @RequireRole({"ROLE_REVIEWER", "ROLE_ADMIN"})
  @Operation(summary = "Revisar un partido",
      description = "Aprueba, observa o rechaza la solicitud. En la misma solicitud se envia evaluationDate como parametro; para observar o rechazar se requiere indicar el motivo.",
      security = @SecurityRequirement(name = "bearerAuth"))
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Revisión registrada"),
      @ApiResponse(responseCode = "400", description = "Decisión o motivo inválidos"),
      @ApiResponse(responseCode = "401", description = "Token ausente o inválido"),
      @ApiResponse(responseCode = "403", description = "Se requiere el rol revisor o administrador"),
      @ApiResponse(responseCode = "404", description = "Partido no encontrado"),
      @ApiResponse(responseCode = "409", description = "El partido ya fue procesado o la elección no está en configuración")
  })
  public ReviewPartyResponse handle(
      @Parameter(description = "ID del partido", example = "12") @PathVariable Long partyId,
      @Parameter(description = "Decisión de revisión", example = "APROBAR")
      @RequestParam ReviewDecision decision,
      @Parameter(description = "Motivo obligatorio para OBSERVAR o RECHAZAR", example = "Falta documentación")
      @RequestParam(required = false) String reason,
      @Parameter(description = "Fecha y hora simulada de la revisión", example = "2027-01-10T12:00:00-06:00")
      @RequestParam @NotNull java.time.OffsetDateTime evaluationDate,
      @Parameter(hidden = true) @RequestAttribute("userId") Long reviewerId) {
    ReviewPartyRequest request = new ReviewPartyRequest(decision, reason, evaluationDate);
    return Mapper.toResponse(useCase.execute(Mapper.toCommand(partyId, reviewerId, request)));
  }
}

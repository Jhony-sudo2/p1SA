package com.sa.elecciones.elections.features.reviewcandidacy.web;

import com.sa.elecciones.elections.domain.ReviewDecision;
import com.sa.elecciones.elections.features.reviewcandidacy.application.ReviewCandidacyUseCase;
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
@Tag(name = "Candidaturas", description = "Revision de candidaturas")
public class ReviewCandidacyEndpoint {
  private final ReviewCandidacyUseCase useCase;

  public ReviewCandidacyEndpoint(ReviewCandidacyUseCase useCase) {
    this.useCase = useCase;
  }

  @PostMapping("/v1/candidacies/{candidacyId}/review")
  @RequireRole({"ROLE_REVIEWER", "ROLE_ADMIN"})
  @Operation(summary = "Revisar una candidatura",
      description = "Aprueba, observa o rechaza la candidatura. En la misma solicitud se envia evaluationDate como parametro; para observar o rechazar se requiere motivo.",
      security = @SecurityRequirement(name = "bearerAuth"))
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Revisión registrada"),
      @ApiResponse(responseCode = "400", description = "Decisión o motivo inválidos"),
      @ApiResponse(responseCode = "401", description = "Token ausente o inválido"),
      @ApiResponse(responseCode = "403", description = "Se requiere el rol revisor o administrador"),
      @ApiResponse(responseCode = "404", description = "Candidatura no encontrada"),
      @ApiResponse(responseCode = "409", description = "La candidatura ya fue procesada o la elección no está en configuración")
  })
  public ReviewCandidacyResponse handle(
      @Parameter(description = "ID de la candidatura", example = "24") @PathVariable Long candidacyId,
      @Parameter(description = "Decisión de revisión", example = "APROBAR")
      @RequestParam ReviewDecision decision,
      @Parameter(description = "Motivo obligatorio para OBSERVAR o RECHAZAR", example = "El CUI no coincide")
      @RequestParam(required = false) String reason,
      @Parameter(description = "Fecha y hora simulada de la revisión", example = "2027-02-10T12:00:00-06:00")
      @RequestParam @NotNull java.time.OffsetDateTime evaluationDate,
      @Parameter(hidden = true) @RequestAttribute("userId") Long reviewerId) {
    ReviewCandidacyRequest request = new ReviewCandidacyRequest(decision, reason, evaluationDate);
    return Mapper.toResponse(useCase.execute(Mapper.toCommand(candidacyId, reviewerId, request)));
  }
}

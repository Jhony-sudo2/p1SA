package com.sa.elecciones.elections.features.correctcandidacy.web;

import com.sa.elecciones.elections.features.correctcandidacy.application.CorrectCandidacyUseCase;
import com.sa.elecciones.shared.decorators.RequireRole;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Candidaturas", description = "Correccion de candidaturas")
public class CorrectCandidacyEndpoint {
  private final CorrectCandidacyUseCase useCase;

  public CorrectCandidacyEndpoint(CorrectCandidacyUseCase useCase) {
    this.useCase = useCase;
  }

  @PutMapping(path = "/v1/candidacies/{candidacyId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  @RequireRole("ROLE_USER")
  @Operation(summary = "Corregir una candidatura observada",
      description = "Permite al representante corregir datos y volver a cargar los documentos de una candidatura observada. evaluationDate se envia en el formulario multipart y se valida contra el plazo de inscripcion.",
      security = @SecurityRequirement(name = "bearerAuth"))
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Candidatura corregida y reenviada a revisión"),
      @ApiResponse(responseCode = "400", description = "CUI, cargo, municipio o archivos inválidos"),
      @ApiResponse(responseCode = "401", description = "Token ausente o inválido"),
      @ApiResponse(responseCode = "403", description = "La candidatura pertenece a otro representante o el usuario no es ciudadano"),
      @ApiResponse(responseCode = "404", description = "Candidatura no encontrada"),
      @ApiResponse(responseCode = "409", description = "La candidatura no está observada o hay conflicto de elegibilidad"),
      @ApiResponse(responseCode = "503", description = "El almacenamiento local de archivos no está disponible")
  })
  public CorrectCandidacyResponse handle(
      @Parameter(description = "ID de la candidatura", example = "24") @PathVariable Long candidacyId,
      @Valid @ModelAttribute CorrectCandidacyRequest request,
      @Parameter(hidden = true) @RequestAttribute("userId") Long representativeId) {
    return Mapper.toResponse(useCase.execute(Mapper.toCommand(candidacyId, representativeId, request)));
  }
}

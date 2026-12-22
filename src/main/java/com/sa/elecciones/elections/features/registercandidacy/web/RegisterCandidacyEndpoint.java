package com.sa.elecciones.elections.features.registercandidacy.web;

import com.sa.elecciones.elections.features.registercandidacy.application.RegisterCandidacyUseCase;
import com.sa.elecciones.shared.decorators.RequireRole;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Candidaturas", description = "Registro y seguimiento de candidaturas")
public class RegisterCandidacyEndpoint {
  private final RegisterCandidacyUseCase useCase;

  public RegisterCandidacyEndpoint(RegisterCandidacyUseCase useCase) {
    this.useCase = useCase;
  }

  @PostMapping(path = "/v1/elections/{electionCode}/parties/{partyId}/candidacies",
      consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  @ResponseStatus(HttpStatus.CREATED)
  @RequireRole("ROLE_USER")
  @Operation(summary = "Registrar una candidatura",
      description = "Registra una candidatura presidencial o municipal antes del cierre de inscripcion, tomando evaluationDate del formulario multipart junto con la fotografia y el documento legal.",
      security = @SecurityRequirement(name = "bearerAuth"))
  @ApiResponses({
      @ApiResponse(responseCode = "201", description = "Candidatura registrada y enviada a revisión"),
      @ApiResponse(responseCode = "400", description = "CUI, cargo, municipio o archivos inválidos"),
      @ApiResponse(responseCode = "401", description = "Token ausente o inválido"),
      @ApiResponse(responseCode = "403", description = "Solo un ciudadano puede actuar como representante"),
      @ApiResponse(responseCode = "404", description = "Elección o partido no encontrado"),
      @ApiResponse(responseCode = "409", description = "Registro cerrado, candidato no elegible o candidatura duplicada"),
      @ApiResponse(responseCode = "503", description = "El almacenamiento local de archivos no está disponible")
  })
  public RegisterCandidacyResponse handle(
      @Parameter(description = "Código de la elección", example = "ELEC-2027")
      @PathVariable String electionCode,
      @Parameter(description = "ID del partido postulante", example = "12") @PathVariable Long partyId,
      @Valid @ModelAttribute RegisterCandidacyRequest request,
      @Parameter(hidden = true) @RequestAttribute("userId") Long representativeId) {
    return Mapper.toResponse(useCase.execute(Mapper.toCommand(electionCode, representativeId,
        partyId, request)));
  }
}

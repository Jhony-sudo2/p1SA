package com.sa.elecciones.elections.features.registerparty.web;

import com.sa.elecciones.elections.features.registerparty.application.RegisterPartyUseCase;
import jakarta.validation.Valid;
import com.sa.elecciones.shared.decorators.RequireRole;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Partidos", description = "Registro y correccion de partidos politicos")
public class RegisterPartyEndpoint {
  private final RegisterPartyUseCase useCase;

  public RegisterPartyEndpoint(RegisterPartyUseCase useCase) {
    this.useCase = useCase;
  }

  @PostMapping(path = "/v1/elections/{electionCode}/parties",
      consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  @ResponseStatus(HttpStatus.CREATED)
  @RequireRole("ROLE_USER")
  @Operation(summary = "Registrar un partido",
      description = "Registra un partido antes del cierre de inscripcion, usando evaluationDate del formulario multipart; logo y documentacion tambien se envian como archivos multipart.",
      security = @SecurityRequirement(name = "bearerAuth"))
  @ApiResponses({
      @ApiResponse(responseCode = "201", description = "Partido registrado y enviado a revisión"),
      @ApiResponse(responseCode = "400", description = "Campos, logo o documento inválidos"),
      @ApiResponse(responseCode = "401", description = "Token ausente o inválido"),
      @ApiResponse(responseCode = "403", description = "Solo un ciudadano puede actuar como representante"),
      @ApiResponse(responseCode = "404", description = "Elección no encontrada"),
      @ApiResponse(responseCode = "409", description = "Registro cerrado o datos duplicados"),
      @ApiResponse(responseCode = "503", description = "El almacenamiento local de archivos no está disponible")
  })
  public RegisterPartyResponse handle(@PathVariable String electionCode,
      @Valid @ModelAttribute RegisterPartyRequest request,
      @Parameter(hidden = true) @RequestAttribute("userId") Long representativeId) {
    return Mapper.toResponse(useCase.execute(Mapper.toCommand(electionCode, representativeId, request)));
  }
}

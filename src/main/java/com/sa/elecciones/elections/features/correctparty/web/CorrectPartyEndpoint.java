package com.sa.elecciones.elections.features.correctparty.web;

import com.sa.elecciones.elections.features.correctparty.application.CorrectPartyUseCase;
import jakarta.validation.Valid;
import com.sa.elecciones.shared.decorators.RequireRole;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Partidos", description = "Registro y correccion de partidos politicos")
public class CorrectPartyEndpoint {
  private final CorrectPartyUseCase useCase;

  public CorrectPartyEndpoint(CorrectPartyUseCase useCase) {
    this.useCase = useCase;
  }

  @PutMapping(path = "/v1/parties/{partyId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  @RequireRole("ROLE_USER")
  @Operation(summary = "Corregir una solicitud de partido observada",
      description = "Permite al representante reemplazar los datos y archivos de una solicitud observada. evaluationDate se envia en el formulario multipart y se valida contra el plazo de inscripcion.",
      security = @SecurityRequirement(name = "bearerAuth"))
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Solicitud corregida y reenviada a revisión"),
      @ApiResponse(responseCode = "400", description = "Campos, logo o documento inválidos"),
      @ApiResponse(responseCode = "401", description = "Token ausente o inválido"),
      @ApiResponse(responseCode = "403", description = "La solicitud pertenece a otro representante o el usuario no es ciudadano"),
      @ApiResponse(responseCode = "404", description = "Partido no encontrado"),
      @ApiResponse(responseCode = "409", description = "La solicitud no está observada o hay datos duplicados"),
      @ApiResponse(responseCode = "503", description = "El almacenamiento local de archivos no está disponible")
  })
  public CorrectPartyResponse handle(
      @Parameter(description = "ID del partido", example = "12") @PathVariable Long partyId,
      @Valid @ModelAttribute CorrectPartyRequest request,
      @Parameter(hidden = true) @RequestAttribute("userId") Long representativeId) {
    return Mapper.toResponse(useCase.execute(Mapper.toCommand(partyId, representativeId, request)));
  }
}

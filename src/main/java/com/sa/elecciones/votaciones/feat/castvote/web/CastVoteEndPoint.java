package com.sa.elecciones.votaciones.feat.castvote.web;

import com.sa.elecciones.shared.errors.InvalidUserException;
import com.sa.elecciones.votaciones.feat.castvote.application.CastVoteUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Votación", description = "Emisión de una papeleta anónima")
public class CastVoteEndPoint {
  private final CastVoteUseCase useCase;

  public CastVoteEndPoint(CastVoteUseCase useCase) {
    this.useCase = useCase;
  }

  @PostMapping("/v1/elections/{electionId}/votes")
  @Operation(summary = "Emitir una papeleta",
      description = "evaluationDate es la fecha simulada de emisión. La papeleta guardada no contiene el identificador del votante ni de su mesa.",
      security = @SecurityRequirement(name = "bearerAuth"))
  @ApiResponses({
      @ApiResponse(responseCode = "201", description = "Voto aceptado"),
      @ApiResponse(responseCode = "400", description = "Selecciones inválidas"),
      @ApiResponse(responseCode = "401", description = "Se requiere autenticación"),
      @ApiResponse(responseCode = "404", description = "Elección no encontrada"),
      @ApiResponse(responseCode = "409", description = "Elección cerrada, votante no habilitado o voto duplicado")
  })
  public ResponseEntity<CastVoteResponse> handle(
      @PathVariable Long electionId,
      @Valid @RequestBody CastVoteRequest request,
      @Parameter(hidden = true) @RequestAttribute(name = "userId", required = false) Long userId) {
    if (userId == null) {
      throw new InvalidUserException("A user token is required");
    }
    CastVoteResponse response = Mapper.toResponse(
        useCase.execute(Mapper.toCommand(electionId, userId, request)));
    return ResponseEntity.status(HttpStatus.CREATED).body(response);
  }
}

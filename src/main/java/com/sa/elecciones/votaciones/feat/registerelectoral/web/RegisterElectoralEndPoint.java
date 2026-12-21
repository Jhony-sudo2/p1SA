package com.sa.elecciones.votaciones.feat.registerelectoral.web;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.sa.elecciones.shared.errors.InvalidUserException;
import com.sa.elecciones.votaciones.feat.registerelectoral.application.RegisterElectoralCommand;
import com.sa.elecciones.votaciones.feat.registerelectoral.application.RegisterElectoralUseCase;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@Tag(name = "Empadronamiento", description = "Registro de ciudadanos para votar en una elección")
public class RegisterElectoralEndPoint {
    private final RegisterElectoralUseCase registerElectoralUseCase;
    public RegisterElectoralEndPoint(RegisterElectoralUseCase registerElectoralUseCase) {
        this.registerElectoralUseCase = registerElectoralUseCase;
    }
    @PostMapping("/v1/elections/{electionId}/register")
    @Operation(summary = "Empadronar al usuario en una elección",
        description = "Asigna una mesa disponible y registra registrationDate como fecha de empadronamiento. "
            + "El usuario se identifica a partir del token Bearer.",
        security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Usuario empadronado"),
        @ApiResponse(responseCode = "400", description = "Fecha de registro faltante o inválida"),
        @ApiResponse(responseCode = "401", description = "Token ausente o inválido"),
        @ApiResponse(responseCode = "404", description = "Usuario o elección no encontrados"),
        @ApiResponse(responseCode = "409", description = "Usuario ya empadronado, elección no disponible o sin cupo"),
        @ApiResponse(responseCode = "422", description = "Ciudadano no elegible según los datos de RENAP")
    })
    public ResponseEntity<RegisterResponse> registerElectoral(
        @Parameter(description = "Identificador de la elección", example = "1")
        @PathVariable Long electionId,
        @Valid @RequestBody RegisterElectoralRequest request,
        @Parameter(hidden = true) @RequestAttribute(name = "userId", required = false) Long userId) {
        if (userId == null) {
            throw new InvalidUserException("A user token is required");
        }
        RegisterElectoralCommand command = Mapper.toCommand(request, electionId, userId);
        RegisterResponse response = Mapper.toResponse(registerElectoralUseCase.execute(command));
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}

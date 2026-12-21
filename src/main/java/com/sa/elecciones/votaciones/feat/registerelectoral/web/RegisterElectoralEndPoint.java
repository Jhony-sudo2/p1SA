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

import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@Tag(name = "Registro", description = "Registro de usuarios para elecciones")
public class RegisterElectoralEndPoint {
    private final RegisterElectoralUseCase registerElectoralUseCase;
    public RegisterElectoralEndPoint(RegisterElectoralUseCase registerElectoralUseCase) {
        this.registerElectoralUseCase = registerElectoralUseCase;
    }
    @PostMapping("/v1/elections/{electionId}/register")
    public ResponseEntity<RegisterResponse> registerElectoral(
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

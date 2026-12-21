package com.sa.elecciones.users.features.auth.web;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.sa.elecciones.users.features.auth.application.LoginCommand;
import com.sa.elecciones.users.features.auth.application.LoginResult;
import com.sa.elecciones.users.features.auth.application.LoginUseCase;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@Tag(name = "Autenticación", description = "Inicio de sesión y emisión de tokens de acceso")
public class LoginEndpoint {
    private final LoginUseCase loginUseCase;
    public LoginEndpoint(LoginUseCase loginUseCase) {
        this.loginUseCase = loginUseCase;
    }
    @PostMapping("/v1/login")
    @Operation(summary = "Iniciar sesión",
        description = "Autentica al usuario con su CUI y contraseña y devuelve un token JWT.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Inicio de sesión exitoso"),
        @ApiResponse(responseCode = "400", description = "CUI o contraseña inválidos o faltantes"),
        @ApiResponse(responseCode = "401", description = "Credenciales incorrectas")
    })
    public ResponseEntity<LoginResponse> login(@RequestBody @Valid LoginRequest request) {
        LoginCommand command = Mapper.toCommand(request);
        LoginResult result = loginUseCase.execute(command);
        LoginResponse response = Mapper.toResponse(result);
        return ResponseEntity.ok(response);
    }
}

package com.sa.elecciones.users.features.register.web;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.sa.elecciones.users.features.register.application.UserRegisterCommand;
import com.sa.elecciones.users.features.register.application.UserRegisterResult;
import com.sa.elecciones.users.features.register.application.UserRegisterUseCase;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@Tag(name = "Usuarios", description = "Registro de cuentas de usuario")
public class UserRegisterEndpoint {
    private final UserRegisterUseCase userRegisterUseCase;
    public UserRegisterEndpoint(UserRegisterUseCase userRegisterUseCase) {
        this.userRegisterUseCase = userRegisterUseCase;
    }

    @PostMapping("/v1/users")
    @Operation(summary = "Registrar un usuario",
        description = "Valida el CUI con RENAP y crea la cuenta con la contraseña protegida.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Usuario registrado"),
        @ApiResponse(responseCode = "400", description = "Solicitud inválida o ciudadano no encontrado en RENAP"),
        @ApiResponse(responseCode = "403", description = "El CUI está deshabilitado"),
        @ApiResponse(responseCode = "409", description = "El CUI o el correo ya están registrados")
    })
    public ResponseEntity<UserRegisterResponse> registerUser(@RequestBody @Valid UserRegisterRequest request) {
        UserRegisterCommand command = Mapper.toCommand(request);
        UserRegisterResult result = userRegisterUseCase.handle(command);
        UserRegisterResponse response = Mapper.toResponse(result);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}

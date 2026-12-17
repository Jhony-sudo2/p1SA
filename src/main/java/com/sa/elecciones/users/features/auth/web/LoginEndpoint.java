package com.sa.elecciones.users.features.auth.web;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.sa.elecciones.users.features.auth.application.LoginCommand;
import com.sa.elecciones.users.features.auth.application.LoginResult;
import com.sa.elecciones.users.features.auth.application.LoginUseCase;

import jakarta.validation.Valid;

@RestController
public class LoginEndpoint {
    private final LoginUseCase loginUseCase;
    public LoginEndpoint(LoginUseCase loginUseCase) {
        this.loginUseCase = loginUseCase;
    }
    @PostMapping("/v1/login")
    public ResponseEntity<LoginResponse> login(@RequestBody @Valid LoginRequest request) {
        LoginCommand command = Mapper.toCommand(request);
        LoginResult result = loginUseCase.execute(command);
        LoginResponse response = Mapper.toResponse(result);
        return ResponseEntity.ok(response);
    }
}

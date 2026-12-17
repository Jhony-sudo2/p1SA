package com.sa.elecciones.users.features.register.web;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.sa.elecciones.users.features.register.application.UserRegisterCommand;
import com.sa.elecciones.users.features.register.application.UserRegisterResult;
import com.sa.elecciones.users.features.register.application.UserRegisterUseCase;

import jakarta.validation.Valid;

@RestController
public class UserRegisterEndpoint {
    private final UserRegisterUseCase userRegisterUseCase;
    public UserRegisterEndpoint(UserRegisterUseCase userRegisterUseCase) {
        this.userRegisterUseCase = userRegisterUseCase;
    }

    @PostMapping("/api/users")
    public ResponseEntity<UserRegisterResponse> registerUser(@RequestBody @Valid UserRegisterRequest request) {
        UserRegisterCommand command = Mapper.toCommand(request);
        UserRegisterResult result = userRegisterUseCase.handle(command);
        UserRegisterResponse response = Mapper.toResponse(result);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}

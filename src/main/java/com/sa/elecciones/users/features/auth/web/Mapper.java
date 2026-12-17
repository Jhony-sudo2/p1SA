package com.sa.elecciones.users.features.auth.web;

import com.sa.elecciones.users.features.auth.application.LoginCommand;
import com.sa.elecciones.users.features.auth.application.LoginResult;

final class Mapper {
    private Mapper() {
    }

    public static LoginResponse toResponse(LoginResult result) {
        return new LoginResponse(
            result.jwtToken(),
            result.cui(),
            result.email(),
            result.name(),
            result.lastName()        
        );
    }

    public static LoginCommand toCommand(LoginRequest request) {
        return new LoginCommand(
            request.cui(),
            request.password()
        );
    }
}

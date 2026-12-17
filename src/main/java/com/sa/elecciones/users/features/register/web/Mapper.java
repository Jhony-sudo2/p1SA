package com.sa.elecciones.users.features.register.web;

import com.sa.elecciones.users.features.register.application.UserRegisterCommand;
import com.sa.elecciones.users.features.register.application.UserRegisterResult;

public class Mapper {
    public static UserRegisterCommand toCommand(UserRegisterRequest request) {
        return new UserRegisterCommand(
            request.cui(),
            request.email(),
            request.password(),
            request.firstName(),
            request.lastName()
        );
    }
    public static UserRegisterResponse toResponse(UserRegisterResult user) {
        return new UserRegisterResponse(
            user.id(),
            user.cui(),
            user.email(),
            user.firstName(),
            user.lastName()
        );
    }
}

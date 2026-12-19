package com.sa.elecciones.users.features.register.application;

public record UserRegisterCommand(
        String cui,
        String email,
        String password
) {
    
}

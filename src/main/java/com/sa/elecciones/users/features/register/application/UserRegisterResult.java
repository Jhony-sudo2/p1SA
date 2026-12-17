package com.sa.elecciones.users.features.register.application;

public record UserRegisterResult(
        Long id,
        String cui,
        String email,
        String firstName,
        String lastName
) {
    
}

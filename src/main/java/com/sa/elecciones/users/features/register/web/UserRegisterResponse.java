package com.sa.elecciones.users.features.register.web;

public record UserRegisterResponse(
    Long id,
    String cui,
    String email,
    String firstName,
    String lastName
) {
    
}

package com.sa.elecciones.users.features.auth.web;

public record LoginResponse(
    String token,
    String cui,
    String email,
    String name,
    String lastName
) {
    
}

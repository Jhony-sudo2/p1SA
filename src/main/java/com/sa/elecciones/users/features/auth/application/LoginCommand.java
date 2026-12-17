package com.sa.elecciones.users.features.auth.application;

public record LoginCommand(
    String cui,
    String password
) {
    
}

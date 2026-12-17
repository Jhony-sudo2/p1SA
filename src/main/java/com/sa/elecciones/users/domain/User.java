package com.sa.elecciones.users.domain;

public record User(
        Long id,
        String cui,
        String email,
        String name,
        String lastName,
        String password
) {
    
}

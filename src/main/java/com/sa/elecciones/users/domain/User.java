package com.sa.elecciones.users.domain;

import java.time.LocalDate;

public record User(
        Long id,
        String cui,
        String email,
        String name,
        String lastName,
        String password,
        LocalDate birthDate
) {
    
}

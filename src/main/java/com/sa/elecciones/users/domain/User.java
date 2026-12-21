package com.sa.elecciones.users.domain;

import java.time.LocalDate;

public record User(
        Long id,
        String cui,
        String email,
        String name,
        String lastName,
        String password,
        LocalDate birthDate,
        UserRole role
) {
    public User(
            Long id,
            String cui,
            String email,
            String name,
            String lastName,
            String password,
            LocalDate birthDate) {
        this(id, cui, email, name, lastName, password, birthDate, UserRole.USER);
    }
}

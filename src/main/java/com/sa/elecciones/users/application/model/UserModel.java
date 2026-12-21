package com.sa.elecciones.users.application.model;

import java.time.LocalDate;

public record UserModel(
    Long id,
    String cui,
    boolean active,
    String email,
    LocalDate birthDate
) {
    
}

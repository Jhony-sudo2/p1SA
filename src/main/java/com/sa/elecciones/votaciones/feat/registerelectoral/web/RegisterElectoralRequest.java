package com.sa.elecciones.votaciones.feat.registerelectoral.web;

import java.time.LocalDate;

import jakarta.validation.constraints.NotNull;

public record RegisterElectoralRequest(
    @NotNull(message = "El campo fecha de registro es obligatorio")
    LocalDate registrationDate
) {
    
}

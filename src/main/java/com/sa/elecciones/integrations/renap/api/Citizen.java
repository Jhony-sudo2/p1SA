package com.sa.elecciones.integrations.renap.api;

import java.time.LocalDate;
import java.time.OffsetDateTime;

public record Citizen(
        String cui,
        String firstNames,
        String lastNames,
        LocalDate birthDate,
        String departmentCode,
        String municipalityCode,
        boolean enabled,
        OffsetDateTime updatedAt
) {}

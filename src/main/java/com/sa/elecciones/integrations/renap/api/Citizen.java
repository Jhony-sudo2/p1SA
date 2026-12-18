package com.sa.elecciones.integrations.renap.api;

import java.time.LocalDate;
import java.time.OffsetDateTime;

public record Citizen(
        String cui,
        String names,
        String surnames,
        LocalDate birthDate,
        String departmentCode,
        String municipalityCode,
        boolean enabled,
        OffsetDateTime lastUpdatedAt
) {}

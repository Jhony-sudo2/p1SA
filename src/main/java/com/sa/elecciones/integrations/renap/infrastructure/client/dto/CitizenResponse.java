package com.sa.elecciones.integrations.renap.infrastructure.client.dto;

import java.time.LocalDate;
import java.time.OffsetDateTime;

public record CitizenResponse (
        String cui,
        String firstNames,
        String lastNames,
        LocalDate birthDate,
        String departmentCode,
        String municipalityCode,
        Boolean enabled,
        OffsetDateTime updatedAt
) {}

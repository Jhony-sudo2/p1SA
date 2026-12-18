package com.sa.elecciones.integrations.renap.infrastructure.client.dto;

public record MunicipalityResponse (
        String code,
        String name,
        String departmentCode
) {}

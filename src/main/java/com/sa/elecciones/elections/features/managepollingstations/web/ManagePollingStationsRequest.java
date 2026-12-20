package com.sa.elecciones.elections.features.managepollingstations.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import java.time.OffsetDateTime;

public record ManagePollingStationsRequest(
    @Schema(description = "Código único del centro en la elección", example = "CENTRO-001")
    @NotBlank @Size(max = 30) String code,
    @Schema(description = "Nombre del centro de votación", example = "Escuela Central")
    @NotBlank @Size(max = 150) String name,
    @Schema(description = "Dirección física del centro", example = "Avenida Central 1-20")
    @NotBlank @Size(max = 255) String address,
    @Schema(description = "Código del departamento", example = "01")
    @NotBlank @Size(max = 10) String departmentCode,
    @Schema(description = "Código del municipio", example = "0101")
    @NotBlank @Size(max = 10) String municipalityCode,
    @Schema(description = "Fecha y hora simulada de la operación", example = "2027-01-10T12:00:00-06:00")
    @NotNull OffsetDateTime evaluationDate) {}

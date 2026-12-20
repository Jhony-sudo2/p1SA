package com.sa.elecciones.elections.features.managetables.web;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.OffsetDateTime;

public record ManageElectoralTablesRequest(
    @Schema(description = "Código de la mesa dentro del centro", example = "MESA-01")
    @NotBlank @Size(max = 30) String code,
    @Schema(description = "Capacidad de votantes; debe ser mayor que cero", example = "400")
    @NotNull @Min(1) Integer capacity,
    @Schema(description = "Fecha y hora simulada de la operación", example = "2027-01-10T12:00:00-06:00")
    @NotNull OffsetDateTime evaluationDate) {}

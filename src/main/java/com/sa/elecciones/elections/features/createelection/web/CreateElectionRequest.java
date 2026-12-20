package com.sa.elecciones.elections.features.createelection.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.OffsetDateTime;

public record CreateElectionRequest(
    @Schema(description = "Código único de la elección", example = "ELEC-2027")
    @NotBlank @Size(max = 50) String code,
    @Schema(description = "Nombre de la elección", example = "Elecciones generales 2027")
    @NotBlank @Size(max = 150) String name,
    @Schema(description = "Fecha límite de inscripción de partidos", example = "2027-01-15T23:59:00-06:00")
    @NotNull OffsetDateTime partyRegistrationDeadline,
    @Schema(description = "Fecha límite de inscripción de candidaturas", example = "2027-02-15T23:59:00-06:00")
    @NotNull OffsetDateTime candidacyRegistrationDeadline,
    @Schema(description = "Fecha límite del padrón electoral", example = "2027-03-15T23:59:00-06:00")
    @NotNull OffsetDateTime voterRegistrationDeadline,
    @Schema(description = "Inicio de la elección", example = "2027-06-01T06:00:00-06:00")
    @NotNull OffsetDateTime startDate,
    @Schema(description = "Fin de la elección", example = "2027-06-01T18:00:00-06:00")
    @NotNull OffsetDateTime endDate,
    @Schema(description = "Fecha y hora simulada para validar el calendario", example = "2026-12-01T12:00:00-06:00")
    @NotNull OffsetDateTime evaluationDate) {}

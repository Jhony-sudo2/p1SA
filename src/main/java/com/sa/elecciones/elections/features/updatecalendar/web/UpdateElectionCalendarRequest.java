package com.sa.elecciones.elections.features.updatecalendar.web;

import jakarta.validation.constraints.NotNull;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.OffsetDateTime;

public record UpdateElectionCalendarRequest(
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

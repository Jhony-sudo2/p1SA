package com.sa.elecciones.elections.features.changeelectionstate.web;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import java.time.OffsetDateTime;

public record ChangeElectionStateRequest(
    @Schema(description = "Fecha y hora simulada en la que se evalúa la transición", example = "2027-03-16T00:00:00-06:00")
    @NotNull OffsetDateTime evaluationDate) {}

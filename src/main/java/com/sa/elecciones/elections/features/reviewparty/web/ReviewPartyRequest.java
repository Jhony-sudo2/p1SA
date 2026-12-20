package com.sa.elecciones.elections.features.reviewparty.web;

import com.sa.elecciones.elections.domain.ReviewDecision;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import java.time.OffsetDateTime;

public record ReviewPartyRequest(ReviewDecision decision, String reason,
    @Schema(description = "Fecha y hora simulada de la revisión", example = "2027-01-10T12:00:00-06:00")
    @NotNull OffsetDateTime evaluationDate) {}

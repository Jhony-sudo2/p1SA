package com.sa.elecciones.elections.application.model;

import com.sa.elecciones.elections.domain.PoliticalState;
import java.time.OffsetDateTime;

public record ReviewHistoryData(
    Long id,
    Long partyId,
    Long candidacyId,
    PoliticalState previousState,
    PoliticalState newState,
    String reason,
    Long reviewedByUserId,
    OffsetDateTime reviewedAt) {}

package com.sa.elecciones.elections.application.model;

import com.sa.elecciones.elections.domain.PoliticalState;
import java.time.OffsetDateTime;

public record PartyData(
    Long id,
    Long electionId,
    String electionCode,
    String code,
    Long createdByUserId,
    String name,
    String acronym,
    String logoFileId,
    String documentationFileId,
    String phone,
    PoliticalState state,
    OffsetDateTime createdAt,
    OffsetDateTime updatedAt) {}

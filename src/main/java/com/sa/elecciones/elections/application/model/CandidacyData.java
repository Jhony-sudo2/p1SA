package com.sa.elecciones.elections.application.model;

import com.sa.elecciones.elections.domain.PoliticalState;
import com.sa.elecciones.elections.domain.PublicOffice;
import java.time.OffsetDateTime;

public record CandidacyData(
    Long id,
    Long electionId,
    String electionCode,
    Long politicalPartyId,
    String partyCode,
    Long createdByUserId,
    String candidateCui,
    PublicOffice publicOffice,
    String municipalityCode,
    String photoFileId,
    String legalDocumentFileId,
    PoliticalState state,
    OffsetDateTime createdAt,
    OffsetDateTime updatedAt) {}

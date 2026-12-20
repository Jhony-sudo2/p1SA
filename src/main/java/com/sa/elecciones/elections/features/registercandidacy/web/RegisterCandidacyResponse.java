package com.sa.elecciones.elections.features.registercandidacy.web;

import java.time.OffsetDateTime;

public record RegisterCandidacyResponse(Long id, Long electionId, String electionCode,
    Long politicalPartyId, String partyCode, Long createdByUserId, String candidateCui,
    String publicOffice, String municipalityCode, String photoFileId, String legalDocumentFileId,
    String state, OffsetDateTime createdAt, OffsetDateTime updatedAt) {}

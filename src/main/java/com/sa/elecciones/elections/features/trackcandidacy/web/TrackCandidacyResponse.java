package com.sa.elecciones.elections.features.trackcandidacy.web;

import java.time.OffsetDateTime;
import java.util.List;

public record TrackCandidacyResponse(CandidacyResponse candidacy, List<ReviewResponse> reviewHistory) {
  public record CandidacyResponse(Long id, Long electionId, String electionCode,
      Long politicalPartyId, String partyCode, Long createdByUserId, String candidateCui,
      String publicOffice, String municipalityCode, String photoFileId, String legalDocumentFileId,
      String state, OffsetDateTime createdAt, OffsetDateTime updatedAt) {}

  public record ReviewResponse(Long id, String previousState, String newState, String reason,
      Long reviewedByUserId, OffsetDateTime reviewedAt) {}
}

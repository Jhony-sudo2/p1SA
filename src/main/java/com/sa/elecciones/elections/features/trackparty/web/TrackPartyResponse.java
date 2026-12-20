package com.sa.elecciones.elections.features.trackparty.web;

import java.time.OffsetDateTime;
import java.util.List;

public record TrackPartyResponse(PartyResponse party, List<ReviewResponse> reviewHistory) {
  public record PartyResponse(Long id, Long electionId, String electionCode, String code,
      Long createdByUserId, String name, String acronym, String logoFileId,
      String documentationFileId, String phone, String state, OffsetDateTime createdAt,
      OffsetDateTime updatedAt) {}

  public record ReviewResponse(Long id, String previousState, String newState, String reason,
      Long reviewedByUserId, OffsetDateTime reviewedAt) {}
}

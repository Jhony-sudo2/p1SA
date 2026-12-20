package com.sa.elecciones.elections.features.trackcandidacy.web;

import com.sa.elecciones.elections.application.model.CandidacyTrackingData;
import com.sa.elecciones.elections.application.model.ReviewHistoryData;
import com.sa.elecciones.elections.features.trackcandidacy.application.TrackCandidacyResult;
import java.util.List;

public final class Mapper {
  private Mapper() {}

  public static TrackCandidacyRequest toRequest(Long representativeId) {
    return new TrackCandidacyRequest(representativeId);
  }

  public static List<TrackCandidacyResponse> toResponse(TrackCandidacyResult result) {
    return result.candidacies().stream().map(Mapper::toTrackingResponse).toList();
  }

  private static TrackCandidacyResponse toTrackingResponse(CandidacyTrackingData data) {
    List<TrackCandidacyResponse.ReviewResponse> history = data.reviewHistory().stream()
        .map(Mapper::toReviewResponse).toList();
    return new TrackCandidacyResponse(toCandidacyResponse(data.candidacy()), history);
  }

  private static TrackCandidacyResponse.CandidacyResponse toCandidacyResponse(
      com.sa.elecciones.elections.application.model.CandidacyData data) {
    return new TrackCandidacyResponse.CandidacyResponse(data.id(), data.electionId(),
        data.electionCode(), data.politicalPartyId(), data.partyCode(), data.createdByUserId(),
        data.candidateCui(), data.publicOffice().name(), data.municipalityCode(), data.photoFileId(),
        data.legalDocumentFileId(), data.state().name(), data.createdAt(), data.updatedAt());
  }

  private static TrackCandidacyResponse.ReviewResponse toReviewResponse(ReviewHistoryData history) {
    return new TrackCandidacyResponse.ReviewResponse(history.id(), history.previousState().name(),
        history.newState().name(), history.reason(), history.reviewedByUserId(), history.reviewedAt());
  }
}

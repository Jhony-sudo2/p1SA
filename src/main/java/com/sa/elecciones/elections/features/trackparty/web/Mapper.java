package com.sa.elecciones.elections.features.trackparty.web;

import com.sa.elecciones.elections.application.model.PartyTrackingData;
import com.sa.elecciones.elections.application.model.ReviewHistoryData;
import com.sa.elecciones.elections.features.trackparty.application.TrackPartyResult;
import java.util.List;

public final class Mapper {
  private Mapper() {}

  public static TrackPartyRequest toRequest(Long representativeId) {
    return new TrackPartyRequest(representativeId);
  }

  public static List<TrackPartyResponse> toResponse(TrackPartyResult result) {
    return result.parties().stream().map(Mapper::toPartyTrackingResponse).toList();
  }

  private static TrackPartyResponse toPartyTrackingResponse(PartyTrackingData data) {
    List<TrackPartyResponse.ReviewResponse> history = data.reviewHistory().stream()
        .map(Mapper::toReviewResponse).toList();
    return new TrackPartyResponse(toPartyResponse(data.party()), history);
  }

  private static TrackPartyResponse.PartyResponse toPartyResponse(
      com.sa.elecciones.elections.application.model.PartyData data) {
    return new TrackPartyResponse.PartyResponse(data.id(), data.electionId(), data.electionCode(),
        data.code(), data.createdByUserId(), data.name(), data.acronym(), data.logoFileId(),
        data.documentationFileId(), data.phone(), data.state().name(), data.createdAt(), data.updatedAt());
  }

  private static TrackPartyResponse.ReviewResponse toReviewResponse(ReviewHistoryData history) {
    return new TrackPartyResponse.ReviewResponse(history.id(), history.previousState().name(),
        history.newState().name(), history.reason(), history.reviewedByUserId(), history.reviewedAt());
  }
}

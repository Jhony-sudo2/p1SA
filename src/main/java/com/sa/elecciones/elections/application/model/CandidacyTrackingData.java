package com.sa.elecciones.elections.application.model;

import java.util.List;

public record CandidacyTrackingData(CandidacyData candidacy, List<ReviewHistoryData> reviewHistory) {
  public CandidacyTrackingData {
    reviewHistory = List.copyOf(reviewHistory);
  }
}

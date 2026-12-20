package com.sa.elecciones.elections.application.model;

import java.util.List;

public record PartyTrackingData(PartyData party, List<ReviewHistoryData> reviewHistory) {
  public PartyTrackingData {
    reviewHistory = List.copyOf(reviewHistory);
  }
}

package com.sa.elecciones.votaciones.application.model;

import java.util.List;

public record PublishedElectionResultsData(
    Long electionId,
    String electionCode,
    String electionName,
    String scope,
    String scopeCode,
    String publicationState,
    List<ElectionResultData> results) {
  public PublishedElectionResultsData {
    results = List.copyOf(results);
  }
}

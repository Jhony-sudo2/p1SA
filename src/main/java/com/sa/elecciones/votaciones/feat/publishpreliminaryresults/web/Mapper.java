package com.sa.elecciones.votaciones.feat.publishpreliminaryresults.web;

import com.sa.elecciones.votaciones.feat.publishpreliminaryresults.application.PublishPreliminaryResultsCommand;
import com.sa.elecciones.votaciones.feat.publishpreliminaryresults.application.PublishPreliminaryResultsResult;

public final class Mapper {
  private Mapper() {}

  public static PublishPreliminaryResultsCommand toCommand(
      Long electionId, PublishPreliminaryResultsRequest request) {
    return new PublishPreliminaryResultsCommand(electionId, request.publicationDate());
  }

  public static PublishPreliminaryResultsResponse toResponse(PublishPreliminaryResultsResult result) {
    return new PublishPreliminaryResultsResponse(
        result.electionId(), "PRELIMINAR", result.publishedResultRows(), result.publishedAt());
  }
}

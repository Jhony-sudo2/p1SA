package com.sa.elecciones.votaciones.feat.consultfinalresults.web;

import com.sa.elecciones.votaciones.application.model.ElectionResultData;
import com.sa.elecciones.votaciones.application.model.PublishedElectionResultsData;
import com.sa.elecciones.votaciones.feat.consultfinalresults.application.ConsultFinalResultsQuery;
import com.sa.elecciones.votaciones.feat.consultfinalresults.application.ConsultFinalResultsResult;
import java.util.List;

public final class Mapper {
  private Mapper() {}

  public static ConsultFinalResultsQuery toQuery(ConsultFinalResultsRequest request) {
    return new ConsultFinalResultsQuery(request.electionId(), request.scope(), request.scopeCode());
  }

  public static ConsultFinalResultsResponse toResponse(ConsultFinalResultsResult useCaseResult) {
    PublishedElectionResultsData result = useCaseResult.results();
    List<ConsultFinalResultsResponse.OfficeResults> offices = result.results().stream()
        .map(Mapper::toOffice)
        .toList();
    return new ConsultFinalResultsResponse(
        result.electionId(), result.electionCode(), result.electionName(), result.scope(),
        result.scopeCode(), result.publicationState(), offices);
  }

  private static ConsultFinalResultsResponse.OfficeResults toOffice(ElectionResultData result) {
    return new ConsultFinalResultsResponse.OfficeResults(
        result.publicOffice().name(), result.blankVotes(), result.blankPercentage(),
        result.totalVotes(), result.calculatedAt(), result.publishedAt(), result.details().stream()
            .map(detail -> new ConsultFinalResultsResponse.CandidateVotes(
                detail.candidacyId(), detail.votes(), detail.percentage()))
            .toList());
  }
}

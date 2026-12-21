package com.sa.elecciones.votaciones.feat.consultpreliminaryresults.web;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public record ConsultPreliminaryResultsResponse(
    Long electionId,
    String electionCode,
    String electionName,
    String scope,
    String scopeCode,
    String publicationState,
    List<OfficeResults> offices) {
  public record OfficeResults(
      String publicOffice,
      long blankVotes,
      BigDecimal blankPercentage,
      long totalVotes,
      OffsetDateTime calculatedAt,
      OffsetDateTime publishedAt,
      List<CandidateVotes> candidates) {}

  public record CandidateVotes(Long candidacyId, long votes, BigDecimal percentage) {}
}

package com.sa.elecciones.elections.features.reviewcandidacy.web;

import com.sa.elecciones.elections.application.model.CandidacyData;
import com.sa.elecciones.elections.features.reviewcandidacy.application.ReviewCandidacyCommand;
import com.sa.elecciones.elections.features.reviewcandidacy.application.ReviewCandidacyResult;

public final class Mapper {
  private Mapper() {}

  public static ReviewCandidacyCommand toCommand(Long candidacyId, Long reviewerId,
      ReviewCandidacyRequest request) {
    return new ReviewCandidacyCommand(candidacyId, reviewerId, request.decision(), request.reason(),
        request.evaluationDate());
  }

  public static ReviewCandidacyResponse toResponse(ReviewCandidacyResult result) {
    CandidacyData candidacy = result.candidacy();
    return new ReviewCandidacyResponse(candidacy.id(), candidacy.electionId(), candidacy.electionCode(),
        candidacy.politicalPartyId(), candidacy.partyCode(), candidacy.createdByUserId(),
        candidacy.candidateCui(), candidacy.publicOffice().name(), candidacy.municipalityCode(),
        candidacy.photoFileId(), candidacy.legalDocumentFileId(), candidacy.state().name(),
        candidacy.createdAt(), candidacy.updatedAt());
  }
}

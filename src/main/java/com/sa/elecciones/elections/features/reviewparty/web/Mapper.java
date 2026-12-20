package com.sa.elecciones.elections.features.reviewparty.web;

import com.sa.elecciones.elections.application.model.PartyData;
import com.sa.elecciones.elections.features.reviewparty.application.ReviewPartyCommand;
import com.sa.elecciones.elections.features.reviewparty.application.ReviewPartyResult;

public final class Mapper {
  private Mapper() {}

  public static ReviewPartyCommand toCommand(Long partyId, Long reviewerId, ReviewPartyRequest request) {
    return new ReviewPartyCommand(partyId, reviewerId, request.decision(), request.reason(),
        request.evaluationDate());
  }

  public static ReviewPartyResponse toResponse(ReviewPartyResult result) {
    PartyData party = result.party();
    return new ReviewPartyResponse(party.id(), party.electionId(), party.electionCode(), party.code(),
        party.createdByUserId(), party.name(), party.acronym(), party.logoFileId(),
        party.documentationFileId(), party.phone(), party.state().name(), party.createdAt(),
        party.updatedAt());
  }
}

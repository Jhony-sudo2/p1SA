package com.sa.elecciones.elections.features.changeelectionstate.web;

import com.sa.elecciones.elections.application.model.ElectionData;
import com.sa.elecciones.elections.features.changeelectionstate.application.ChangeElectionStateCommand;
import com.sa.elecciones.elections.features.changeelectionstate.application.ChangeElectionStateResult;

public final class Mapper {
  private Mapper() {}

  public static ChangeElectionStateCommand toCommand(String electionCode, Long actorUserId,
      ChangeElectionStateRequest request) {
    return new ChangeElectionStateCommand(electionCode, actorUserId, request.evaluationDate());
  }

  public static ChangeElectionStateResponse toResponse(ChangeElectionStateResult result) {
    ElectionData election = result.election();
    return new ChangeElectionStateResponse(election.id(), election.code(), election.name(),
        election.partyRegistrationDeadline(), election.candidacyRegistrationDeadline(),
        election.voterRegistrationDeadline(), election.startDate(), election.endDate(),
        election.state().name(), election.createdAt(), election.updatedAt());
  }
}

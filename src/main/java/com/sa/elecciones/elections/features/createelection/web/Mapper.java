package com.sa.elecciones.elections.features.createelection.web;

import com.sa.elecciones.elections.application.model.ElectionData;
import com.sa.elecciones.elections.features.createelection.application.CreateElectionCommand;
import com.sa.elecciones.elections.features.createelection.application.CreateElectionResult;

public final class Mapper {
  private Mapper() {}

  public static CreateElectionCommand toCommand(CreateElectionRequest request) {
    return new CreateElectionCommand(request.code(), request.name(), request.partyRegistrationDeadline(),
        request.candidacyRegistrationDeadline(), request.voterRegistrationDeadline(),
        request.startDate(), request.endDate(), request.evaluationDate());
  }

  public static CreateElectionResponse toResponse(CreateElectionResult result) {
    ElectionData election = result.election();
    return new CreateElectionResponse(election.id(), election.code(), election.name(),
        election.partyRegistrationDeadline(), election.candidacyRegistrationDeadline(),
        election.voterRegistrationDeadline(), election.startDate(), election.endDate(),
        election.state().name(), election.createdAt(), election.updatedAt());
  }
}

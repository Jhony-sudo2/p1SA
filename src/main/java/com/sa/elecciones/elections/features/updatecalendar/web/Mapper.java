package com.sa.elecciones.elections.features.updatecalendar.web;

import com.sa.elecciones.elections.application.model.ElectionData;
import com.sa.elecciones.elections.features.updatecalendar.application.UpdateCalendarCommand;
import com.sa.elecciones.elections.features.updatecalendar.application.UpdateElectionCalendarResult;

public final class Mapper {
  private Mapper() {}

  public static UpdateCalendarCommand toCommand(UpdateElectionCalendarRequest request) {
    return new UpdateCalendarCommand(request.partyRegistrationDeadline(),
        request.candidacyRegistrationDeadline(), request.voterRegistrationDeadline(),
        request.startDate(), request.endDate(), request.evaluationDate());
  }

  public static UpdateElectionCalendarResponse toResponse(UpdateElectionCalendarResult result) {
    ElectionData election = result.election();
    return new UpdateElectionCalendarResponse(election.id(), election.code(), election.name(),
        election.partyRegistrationDeadline(), election.candidacyRegistrationDeadline(),
        election.voterRegistrationDeadline(), election.startDate(), election.endDate(),
        election.state().name(), election.createdAt(), election.updatedAt());
  }
}

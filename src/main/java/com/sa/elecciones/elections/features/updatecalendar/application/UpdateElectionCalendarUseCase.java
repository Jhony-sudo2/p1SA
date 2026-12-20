package com.sa.elecciones.elections.features.updatecalendar.application;

import com.sa.elecciones.elections.application.exception.ElectionConflictException;
import com.sa.elecciones.elections.application.exception.ElectionNotFoundException;
import com.sa.elecciones.elections.application.model.ElectionData;
import com.sa.elecciones.elections.application.port.out.IElectionRepository;
import com.sa.elecciones.elections.domain.Election;
import com.sa.elecciones.elections.domain.ElectionState;
import java.time.OffsetDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UpdateElectionCalendarUseCase {
  private final IElectionRepository electionRepository;

  public UpdateElectionCalendarUseCase(IElectionRepository electionRepository) {
    this.electionRepository = electionRepository;
  }

  @Transactional
  public UpdateElectionCalendarResult execute(String code, UpdateCalendarCommand command) {
    ElectionData current = electionRepository.findElectionByCode(code)
        .orElseThrow(() -> new ElectionNotFoundException("Election not found"));
    if (current.state() != ElectionState.CONFIGURACION) {
      throw new ElectionConflictException("Calendar can only change during CONFIGURACION");
    }
    Election.validateCalendar(command.evaluationDate(), command.partyRegistrationDeadline(),
        command.candidacyRegistrationDeadline(), command.voterRegistrationDeadline(),
        command.startDate(), command.endDate());
    ElectionData updated = new ElectionData(current.id(), current.code(), current.name(),
        command.partyRegistrationDeadline(), command.candidacyRegistrationDeadline(),
        command.voterRegistrationDeadline(), command.startDate(), command.endDate(),
        current.createdAt(), command.evaluationDate(), current.state());
    return new UpdateElectionCalendarResult(electionRepository.saveElection(updated));
  }
}

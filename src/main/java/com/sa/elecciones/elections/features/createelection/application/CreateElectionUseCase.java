package com.sa.elecciones.elections.features.createelection.application;

import com.sa.elecciones.elections.application.exception.ElectionConflictException;
import com.sa.elecciones.elections.application.model.ElectionData;
import com.sa.elecciones.elections.application.port.out.IElectionRepository;
import com.sa.elecciones.elections.domain.Election;
import com.sa.elecciones.elections.domain.ElectionState;
import com.sa.elecciones.elections.features.createelection.application.port.out.ICreateElectionRepository;
import java.time.OffsetDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CreateElectionUseCase {
  private final IElectionRepository electionRepository;
  private final ICreateElectionRepository createElectionRepository;

  public CreateElectionUseCase(
      IElectionRepository electionRepository, ICreateElectionRepository createElectionRepository) {
    this.electionRepository = electionRepository;
    this.createElectionRepository = createElectionRepository;
  }

  @Transactional
  public CreateElectionResult execute(CreateElectionCommand command) {
    Election.validateCalendar(command.evaluationDate(), command.partyRegistrationDeadline(),
        command.candidacyRegistrationDeadline(), command.voterRegistrationDeadline(),
        command.startDate(), command.endDate());
    if (command.code() == null || command.code().isBlank()
        || command.name() == null || command.name().isBlank()) {
      throw new IllegalArgumentException("Election code and name are required");
    }
    if (createElectionRepository.existsElectionByCode(command.code().trim())) {
      throw new ElectionConflictException("Election code already exists");
    }
    if (createElectionRepository.existsUnpublishedElection()) {
      throw new ElectionConflictException("An unpublished election already exists");
    }
    OffsetDateTime evaluationDate = command.evaluationDate();
    ElectionData election = new ElectionData(null, command.code().trim(), command.name().trim(),
        command.partyRegistrationDeadline(), command.candidacyRegistrationDeadline(),
        command.voterRegistrationDeadline(), command.startDate(), command.endDate(), evaluationDate, null,
        ElectionState.CONFIGURACION);
    return new CreateElectionResult(electionRepository.saveElection(election));
  }
}

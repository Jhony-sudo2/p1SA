package com.sa.elecciones.elections.features.changeelectionstate.application;

import com.sa.elecciones.elections.application.exception.ElectionConflictException;
import com.sa.elecciones.elections.application.exception.ElectionNotFoundException;
import com.sa.elecciones.elections.application.model.ElectionChangeData;
import com.sa.elecciones.elections.application.model.ElectionData;
import com.sa.elecciones.elections.application.model.PollingStationData;
import com.sa.elecciones.elections.application.port.out.IElectionChangeRepository;
import com.sa.elecciones.elections.application.port.out.IElectionRepository;
import com.sa.elecciones.elections.application.port.out.ICandidacyRepository;
import com.sa.elecciones.elections.application.port.out.IPollingStationRepository;
import com.sa.elecciones.elections.domain.ElectionState;
import com.sa.elecciones.elections.domain.PublicOffice;
import com.sa.elecciones.elections.features.changeelectionstate.application.port.out.IElectionResultsPort;
import java.time.OffsetDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ChangeElectionStateUseCase {
  private final IElectionRepository electionRepository;
  private final IElectionChangeRepository changeRepository;
  private final ICandidacyRepository candidacyRepository;
  private final IPollingStationRepository stationRepository;
  private final IElectionResultsPort resultsPort;

  public ChangeElectionStateUseCase(IElectionRepository electionRepository,
      IElectionChangeRepository changeRepository, ICandidacyRepository candidacyRepository,
      IPollingStationRepository stationRepository, IElectionResultsPort resultsPort) {
    this.electionRepository = electionRepository;
    this.changeRepository = changeRepository;
    this.candidacyRepository = candidacyRepository;
    this.stationRepository = stationRepository;
    this.resultsPort = resultsPort;
  }

  @Transactional
  public ChangeElectionStateResult execute(ChangeElectionStateCommand command) {
    ElectionData current = electionRepository.findElectionByCodeForUpdate(command.electionCode())
        .orElseThrow(() -> new ElectionNotFoundException("Election not found"));
    ElectionState next = nextState(current.state());
    OffsetDateTime evaluationDate = command.evaluationDate();
    if (evaluationDate == null) {
      throw new IllegalArgumentException("Evaluation date is required");
    }
    if (current.state() == ElectionState.CONFIGURACION) {
      require(!evaluationDate.isBefore(current.voterRegistrationDeadline()),
          "Voter registration deadline has not passed");
      require(candidacyRepository.hasApprovedPresidency(current.id()),
          "At least one approved presidential candidacy is required");
      require(stationRepository.hasAnyStation(current.id()), "At least one polling station is required");
      require(stationRepository.everyStationHasTable(current.id()),
          "Every polling station must have at least one electoral table");
      for (PollingStationData station : stationRepository.findStationsByElectionId(current.id())) {
        require(candidacyRepository.hasApprovedOffice(current.id(), PublicOffice.ALCALDIA,
                station.municipalityCode()),
            "An approved mayoral candidacy is required for municipality "
                + station.municipalityCode());
      }
    } else if (current.state() == ElectionState.PROGRAMADA) {
      require(!evaluationDate.isBefore(current.startDate()), "Election start time has not arrived");
      require(evaluationDate.isBefore(current.endDate()), "Election end time has already passed");
    } else if (current.state() == ElectionState.ABIERTA) {
      require(!evaluationDate.isBefore(current.endDate()), "Election end time has not arrived");
      resultsPort.closeAndTally(current.id(), evaluationDate);
    } else if (current.state() == ElectionState.CERRADA) {
      require(!evaluationDate.isBefore(current.endDate()),
          "Final results cannot be published before the election ends");
      resultsPort.publishFinalResults(current.id(), evaluationDate);
    }
    ElectionData updated = new ElectionData(current.id(), current.code(), current.name(),
        current.partyRegistrationDeadline(), current.candidacyRegistrationDeadline(),
        current.voterRegistrationDeadline(), current.startDate(), current.endDate(),
        current.createdAt(), evaluationDate, next);
    ElectionData saved = electionRepository.saveElection(updated);
    changeRepository.saveElectionChange(new ElectionChangeData(null, current.id(), current.state(), next,
        command.actorUserId(), evaluationDate));
    return new ChangeElectionStateResult(saved);
  }

  private ElectionState nextState(ElectionState current) {
    return switch (current) {
      case CONFIGURACION -> ElectionState.PROGRAMADA;
      case PROGRAMADA -> ElectionState.ABIERTA;
      case ABIERTA -> ElectionState.CERRADA;
      case CERRADA -> ElectionState.PUBLICADA;
      case PUBLICADA -> throw new ElectionConflictException("A published election cannot change state");
    };
  }

  private void require(boolean condition, String message) {
    if (!condition) {
      throw new ElectionConflictException(message);
    }
  }
}

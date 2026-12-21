package com.sa.elecciones.elections;

import static com.sa.elecciones.elections.ElectionTestFixtures.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.sa.elecciones.elections.application.exception.ElectionConflictException;
import com.sa.elecciones.elections.application.model.ElectionChangeData;
import com.sa.elecciones.elections.application.model.ElectionData;
import com.sa.elecciones.elections.application.port.out.ICandidacyRepository;
import com.sa.elecciones.elections.application.port.out.IElectionChangeRepository;
import com.sa.elecciones.elections.application.port.out.IElectionRepository;
import com.sa.elecciones.elections.application.port.out.IPollingStationRepository;
import com.sa.elecciones.elections.domain.ElectionState;
import com.sa.elecciones.elections.domain.PublicOffice;
import com.sa.elecciones.elections.features.changeelectionstate.application.ChangeElectionStateCommand;
import com.sa.elecciones.elections.features.changeelectionstate.application.ChangeElectionStateUseCase;
import com.sa.elecciones.elections.features.changeelectionstate.application.port.out.IElectionResultsPort;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ChangeElectionStateUseCaseTest {
  @Mock private IElectionRepository electionRepository;
  @Mock private IElectionChangeRepository changeRepository;
  @Mock private ICandidacyRepository candidacyRepository;
  @Mock private IPollingStationRepository stationRepository;
  @Mock private IElectionResultsPort resultsPort;

  @InjectMocks
  private ChangeElectionStateUseCase useCase;

  @Test
  void scheduledElectionCannotOpenBeforeItsStartDate() {
    givenCurrentState(ElectionState.PROGRAMADA);
    ChangeElectionStateCommand command = command(ELECTION_START.minusSeconds(1));

    assertThrows(ElectionConflictException.class, () -> useCase.execute(command));

    verify(electionRepository, never()).saveElection(any(ElectionData.class));
    verify(changeRepository, never()).saveElectionChange(any(ElectionChangeData.class));
  }

  @Test
  void scheduledElectionOpensAtItsStartDateAndRecordsTheSubmittedDate() {
    givenCurrentState(ElectionState.PROGRAMADA);
    when(electionRepository.saveElection(any(ElectionData.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));
    when(changeRepository.saveElectionChange(any(ElectionChangeData.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    useCase.execute(command(ELECTION_START));

    ArgumentCaptor<ElectionData> electionCaptor = ArgumentCaptor.forClass(ElectionData.class);
    verify(electionRepository).saveElection(electionCaptor.capture());
    assertEquals(ElectionState.ABIERTA, electionCaptor.getValue().state());
    assertEquals(ELECTION_START, electionCaptor.getValue().updatedAt());
    verify(resultsPort, never()).closeAndTally(any(), any());
  }

  @Test
  void scheduledElectionCannotOpenAtOrAfterItsEndDate() {
    givenCurrentState(ElectionState.PROGRAMADA);

    assertThrows(ElectionConflictException.class, () -> useCase.execute(command(ELECTION_END)));

    verify(electionRepository, never()).saveElection(any(ElectionData.class));
  }

  @Test
  void openElectionClosesAtEndDateAndRequestsResultsTally() {
    givenCurrentState(ElectionState.ABIERTA);
    when(electionRepository.saveElection(any(ElectionData.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));
    when(changeRepository.saveElectionChange(any(ElectionChangeData.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    useCase.execute(command(ELECTION_END));

    verify(resultsPort).closeAndTally(1L, ELECTION_END);
    ArgumentCaptor<ElectionChangeData> changeCaptor = ArgumentCaptor.forClass(ElectionChangeData.class);
    verify(changeRepository).saveElectionChange(changeCaptor.capture());
    assertEquals(ELECTION_END, changeCaptor.getValue().changedAt());
    assertEquals(ElectionState.CERRADA, changeCaptor.getValue().newState());
  }

  @Test
  void configurationCannotEndBeforeVoterRegistrationDeadline() {
    givenCurrentState(ElectionState.CONFIGURACION);

    assertThrows(ElectionConflictException.class,
        () -> useCase.execute(command(VOTER_DEADLINE.minusSeconds(1))));

    verify(candidacyRepository, never()).hasApprovedPresidency(1L);
    verify(electionRepository, never()).saveElection(any(ElectionData.class));
  }

  @Test
  void configurationCanBeScheduledAtVoterRegistrationDeadlineWhenReady() {
    givenCurrentState(ElectionState.CONFIGURACION);
    when(candidacyRepository.hasApprovedPresidency(1L)).thenReturn(true);
    when(stationRepository.hasAnyStation(1L)).thenReturn(true);
    when(stationRepository.everyStationHasTable(1L)).thenReturn(true);
    when(stationRepository.findStationsByElectionId(1L)).thenReturn(List.of());
    when(electionRepository.saveElection(any(ElectionData.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));
    when(changeRepository.saveElectionChange(any(ElectionChangeData.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    useCase.execute(command(VOTER_DEADLINE));

    ArgumentCaptor<ElectionData> captor = ArgumentCaptor.forClass(ElectionData.class);
    verify(electionRepository).saveElection(captor.capture());
    assertEquals(ElectionState.PROGRAMADA, captor.getValue().state());
    assertEquals(VOTER_DEADLINE, captor.getValue().updatedAt());
    verify(candidacyRepository, never()).hasApprovedOffice(1L, PublicOffice.ALCALDIA, "0101");
  }

  @Test
  void closedElectionPublishesFinalResultsWithSubmittedDate() {
    givenCurrentState(ElectionState.CERRADA);
    when(electionRepository.saveElection(any(ElectionData.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));
    when(changeRepository.saveElectionChange(any(ElectionChangeData.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    useCase.execute(command(ELECTION_END.plusMinutes(10)));

    verify(resultsPort).publishFinalResults(1L, ELECTION_END.plusMinutes(10));
    ArgumentCaptor<ElectionData> electionCaptor = ArgumentCaptor.forClass(ElectionData.class);
    verify(electionRepository).saveElection(electionCaptor.capture());
    assertEquals(ElectionState.PUBLICADA, electionCaptor.getValue().state());
    assertEquals(ELECTION_END.plusMinutes(10), electionCaptor.getValue().updatedAt());
  }

  @Test
  void closedElectionCannotPublishFinalResultsBeforeElectionEnds() {
    givenCurrentState(ElectionState.CERRADA);

    assertThrows(ElectionConflictException.class,
        () -> useCase.execute(command(ELECTION_END.minusSeconds(1))));

    verify(resultsPort, never()).publishFinalResults(any(), any());
    verify(electionRepository, never()).saveElection(any(ElectionData.class));
  }

  private void givenCurrentState(ElectionState state) {
    when(electionRepository.findElectionByCodeForUpdate(ELECTION_CODE))
        .thenReturn(Optional.of(election(state)));
  }

  private ChangeElectionStateCommand command(OffsetDateTime evaluationDate) {
    return new ChangeElectionStateCommand(ELECTION_CODE, 90L, evaluationDate);
  }
}

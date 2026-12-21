package com.sa.elecciones.elections;

import static com.sa.elecciones.elections.ElectionTestFixtures.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.sa.elecciones.elections.application.exception.ElectionConflictException;
import com.sa.elecciones.elections.application.model.ElectionData;
import com.sa.elecciones.elections.application.port.out.IElectionRepository;
import com.sa.elecciones.elections.domain.ElectionState;
import com.sa.elecciones.elections.features.createelection.application.CreateElectionCommand;
import com.sa.elecciones.elections.features.createelection.application.CreateElectionUseCase;
import com.sa.elecciones.elections.features.createelection.application.port.out.ICreateElectionRepository;
import com.sa.elecciones.elections.features.updatecalendar.application.UpdateCalendarCommand;
import com.sa.elecciones.elections.features.updatecalendar.application.UpdateElectionCalendarUseCase;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ElectionCalendarUseCaseTest {
  @Mock
  private IElectionRepository electionRepository;

  @Mock
  private ICreateElectionRepository createElectionRepository;

  @InjectMocks
  private CreateElectionUseCase createElectionUseCase;

  @InjectMocks
  private UpdateElectionCalendarUseCase updateElectionCalendarUseCase;

  @Test
  void createStoresTheCalendarAndTimestampFromTheRequest() {
    when(createElectionRepository.existsElectionByCode(ELECTION_CODE)).thenReturn(false);
    when(createElectionRepository.existsUnpublishedElection()).thenReturn(false);
    when(electionRepository.saveElection(any(ElectionData.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));
    CreateElectionCommand command = new CreateElectionCommand(" ELEC-2027 ", " Elecciones 2027 ",
        PARTY_DEADLINE, CANDIDACY_DEADLINE, VOTER_DEADLINE, ELECTION_START, ELECTION_END,
        EVALUATION_DATE);

    createElectionUseCase.execute(command);

    ArgumentCaptor<ElectionData> captor = ArgumentCaptor.forClass(ElectionData.class);
    verify(electionRepository).saveElection(captor.capture());
    assertEquals(ELECTION_CODE, captor.getValue().code());
    assertEquals("Elecciones 2027", captor.getValue().name());
    assertEquals(EVALUATION_DATE, captor.getValue().createdAt());
    assertEquals(ElectionState.CONFIGURACION, captor.getValue().state());
  }

  @Test
  void createRejectsAnEvaluationDateAfterTheFirstDeadline() {
    CreateElectionCommand command = new CreateElectionCommand(ELECTION_CODE, "Elecciones 2027",
        PARTY_DEADLINE, CANDIDACY_DEADLINE, VOTER_DEADLINE, ELECTION_START, ELECTION_END,
        PARTY_DEADLINE);

    assertThrows(IllegalArgumentException.class, () -> createElectionUseCase.execute(command));

    verify(electionRepository, never()).saveElection(any(ElectionData.class));
    verify(createElectionRepository, never()).existsElectionByCode(any());
  }

  @Test
  void updateStoresSubmittedEvaluationDateAndKeepsCreationDate() {
    ElectionData current = election(ElectionState.CONFIGURACION);
    when(electionRepository.findElectionByCode(ELECTION_CODE)).thenReturn(Optional.of(current));
    when(electionRepository.saveElection(any(ElectionData.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));
    UpdateCalendarCommand command = new UpdateCalendarCommand(PARTY_DEADLINE, CANDIDACY_DEADLINE,
        VOTER_DEADLINE, ELECTION_START, ELECTION_END, EVALUATION_DATE);

    updateElectionCalendarUseCase.execute(ELECTION_CODE, command);

    ArgumentCaptor<ElectionData> captor = ArgumentCaptor.forClass(ElectionData.class);
    verify(electionRepository).saveElection(captor.capture());
    assertEquals(current.createdAt(), captor.getValue().createdAt());
    assertEquals(EVALUATION_DATE, captor.getValue().updatedAt());
  }

  @Test
  void updateRejectsCalendarChangesAfterConfiguration() {
    when(electionRepository.findElectionByCode(ELECTION_CODE))
        .thenReturn(Optional.of(election(ElectionState.PROGRAMADA)));
    UpdateCalendarCommand command = new UpdateCalendarCommand(PARTY_DEADLINE, CANDIDACY_DEADLINE,
        VOTER_DEADLINE, ELECTION_START, ELECTION_END, EVALUATION_DATE);

    assertThrows(ElectionConflictException.class,
        () -> updateElectionCalendarUseCase.execute(ELECTION_CODE, command));

    verify(electionRepository, never()).saveElection(any(ElectionData.class));
  }
}

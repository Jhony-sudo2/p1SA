package com.sa.elecciones.votaciones.feat.publishpreliminaryresults.application;

import static com.sa.elecciones.votaciones.VotacionesTestFixtures.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.sa.elecciones.elections.application.api.IElection;
import com.sa.elecciones.elections.domain.ElectionState;
import com.sa.elecciones.votaciones.application.exception.VotacionesConflictException;
import com.sa.elecciones.votaciones.application.port.out.IElectionResultsRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PublishPreliminaryResultsUseCaseTest {
  @Mock private IElection electionService;
  @Mock private IElectionResultsRepository resultsRepository;
  @InjectMocks private PublishPreliminaryResultsUseCase useCase;

  @Test
  void publishesAllUnpublishedResultsAndStoresSubmittedDate() {
    when(electionService.findElectionByIdForUpdate(ELECTION_ID))
        .thenReturn(Optional.of(election(ElectionState.CERRADA)));
    when(resultsRepository.countByElectionAndPublicationState(ELECTION_ID, "SIN_PUBLICAR"))
        .thenReturn(4L);
    when(resultsRepository.countByElectionAndPublicationState(ELECTION_ID, "PRELIMINAR"))
        .thenReturn(0L);
    when(resultsRepository.countByElectionAndPublicationState(ELECTION_ID, "DEFINITIVO"))
        .thenReturn(0L);
    when(resultsRepository.publishPreliminaryResults(ELECTION_ID, ELECTION_END)).thenReturn(4);

    PublishPreliminaryResultsResult result = useCase.execute(
        new PublishPreliminaryResultsCommand(ELECTION_ID, ELECTION_END));

    assertEquals(4, result.publishedResultRows());
    assertEquals(ELECTION_END, result.publishedAt());
    verify(resultsRepository).publishPreliminaryResults(ELECTION_ID, ELECTION_END);
  }

  @Test
  void rejectsPublicationBeforeElectionEnd() {
    when(electionService.findElectionByIdForUpdate(ELECTION_ID))
        .thenReturn(Optional.of(election(ElectionState.CERRADA)));

    assertThrows(VotacionesConflictException.class,
        () -> useCase.execute(new PublishPreliminaryResultsCommand(
            ELECTION_ID, ELECTION_END.minusSeconds(1))));

    verify(resultsRepository, never()).publishPreliminaryResults(
        org.mockito.ArgumentMatchers.anyLong(), org.mockito.ArgumentMatchers.any());
  }

  @Test
  void rejectsPartialOrPreviouslyPublishedResultSets() {
    when(electionService.findElectionByIdForUpdate(ELECTION_ID))
        .thenReturn(Optional.of(election(ElectionState.CERRADA)));
    when(resultsRepository.countByElectionAndPublicationState(ELECTION_ID, "SIN_PUBLICAR"))
        .thenReturn(3L);
    when(resultsRepository.countByElectionAndPublicationState(ELECTION_ID, "PRELIMINAR"))
        .thenReturn(1L);
    when(resultsRepository.countByElectionAndPublicationState(ELECTION_ID, "DEFINITIVO"))
        .thenReturn(0L);

    assertThrows(VotacionesConflictException.class,
        () -> useCase.execute(new PublishPreliminaryResultsCommand(ELECTION_ID, ELECTION_END)));

    verify(resultsRepository, never()).publishPreliminaryResults(
        org.mockito.ArgumentMatchers.anyLong(), org.mockito.ArgumentMatchers.any());
  }
}

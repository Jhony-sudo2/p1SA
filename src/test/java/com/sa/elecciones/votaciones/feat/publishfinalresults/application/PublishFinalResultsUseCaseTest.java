package com.sa.elecciones.votaciones.feat.publishfinalresults.application;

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
class PublishFinalResultsUseCaseTest {
  @Mock private IElection electionService;
  @Mock private IElectionResultsRepository resultsRepository;
  @InjectMocks private PublishFinalResultsUseCase useCase;

  @Test
  void publishesPreliminaryResultsAsDefinitiveWithoutRetallying() {
    when(electionService.findElectionByIdForUpdate(ELECTION_ID))
        .thenReturn(Optional.of(election(ElectionState.CERRADA)));
    when(resultsRepository.countByElectionAndPublicationState(ELECTION_ID, "PRELIMINAR"))
        .thenReturn(4L);
    when(resultsRepository.countByElectionAndPublicationState(ELECTION_ID, "SIN_PUBLICAR"))
        .thenReturn(0L);
    when(resultsRepository.countByElectionAndPublicationState(ELECTION_ID, "DEFINITIVO"))
        .thenReturn(0L);
    when(resultsRepository.publishFinalResults(ELECTION_ID, ELECTION_END)).thenReturn(4);

    PublishFinalResultsResult result = useCase.execute(
        new PublishFinalResultsCommand(ELECTION_ID, ELECTION_END));

    assertEquals(4, result.publishedResultRows());
    assertEquals(ELECTION_END, result.publishedAt());
    verify(resultsRepository).publishFinalResults(ELECTION_ID, ELECTION_END);
  }

  @Test
  void requiresEveryResultToBePreliminaryBeforeFinalPublication() {
    when(electionService.findElectionByIdForUpdate(ELECTION_ID))
        .thenReturn(Optional.of(election(ElectionState.CERRADA)));
    when(resultsRepository.countByElectionAndPublicationState(ELECTION_ID, "PRELIMINAR"))
        .thenReturn(3L);
    when(resultsRepository.countByElectionAndPublicationState(ELECTION_ID, "SIN_PUBLICAR"))
        .thenReturn(1L);
    when(resultsRepository.countByElectionAndPublicationState(ELECTION_ID, "DEFINITIVO"))
        .thenReturn(0L);

    assertThrows(VotacionesConflictException.class,
        () -> useCase.execute(new PublishFinalResultsCommand(ELECTION_ID, ELECTION_END)));

    verify(resultsRepository, never()).publishFinalResults(
        org.mockito.ArgumentMatchers.anyLong(), org.mockito.ArgumentMatchers.any());
  }

  @Test
  void rejectsPublishingFinalResultsBeforeElectionEnd() {
    when(electionService.findElectionByIdForUpdate(ELECTION_ID))
        .thenReturn(Optional.of(election(ElectionState.CERRADA)));

    assertThrows(VotacionesConflictException.class,
        () -> useCase.execute(new PublishFinalResultsCommand(
            ELECTION_ID, ELECTION_END.minusSeconds(1))));

    verify(resultsRepository, never()).countByElectionAndPublicationState(
        org.mockito.ArgumentMatchers.anyLong(), org.mockito.ArgumentMatchers.anyString());
  }
}

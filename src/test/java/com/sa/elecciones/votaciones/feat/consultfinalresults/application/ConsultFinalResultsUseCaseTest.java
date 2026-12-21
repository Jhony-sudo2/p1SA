package com.sa.elecciones.votaciones.feat.consultfinalresults.application;

import static com.sa.elecciones.votaciones.VotacionesTestFixtures.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import com.sa.elecciones.elections.application.api.IElection;
import com.sa.elecciones.elections.domain.ElectionState;
import com.sa.elecciones.elections.domain.PublicOffice;
import com.sa.elecciones.votaciones.application.exception.VotacionesNotFoundException;
import com.sa.elecciones.votaciones.application.port.out.IElectionResultsRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConsultFinalResultsUseCaseTest {
  @Mock private IElection electionService;
  @Mock private IElectionResultsRepository resultsRepository;
  @InjectMocks private ConsultFinalResultsUseCase useCase;

  @Test
  void returnsDefinitiveResultsForPublishedElection() {
    when(electionService.findElectionById(ELECTION_ID))
        .thenReturn(Optional.of(election(ElectionState.PUBLICADA)));
    when(resultsRepository.findByElectionAndScope(ELECTION_ID, "NACIONAL", "NACIONAL"))
        .thenReturn(List.of(result(PublicOffice.PRESIDENCIA, "NACIONAL", "NACIONAL", "DEFINITIVO")));

    ConsultFinalResultsResult result = useCase.execute(
        new ConsultFinalResultsQuery(ELECTION_ID, "NACIONAL", "NACIONAL"));

    assertEquals("DEFINITIVO", result.results().publicationState());
    assertEquals("ELEC-2027", result.results().electionCode());
    assertEquals(1, result.results().results().size());
  }

  @Test
  void doesNotExposeFinalResultsBeforeElectionIsPublished() {
    when(electionService.findElectionById(ELECTION_ID))
        .thenReturn(Optional.of(election(ElectionState.CERRADA)));

    assertThrows(VotacionesNotFoundException.class,
        () -> useCase.execute(new ConsultFinalResultsQuery(ELECTION_ID, "NACIONAL", "NACIONAL")));
  }

  @Test
  void rejectsFinalResultsThatAreNotDefinitive() {
    when(electionService.findElectionById(ELECTION_ID))
        .thenReturn(Optional.of(election(ElectionState.PUBLICADA)));
    when(resultsRepository.findByElectionAndScope(ELECTION_ID, "NACIONAL", "NACIONAL"))
        .thenReturn(List.of(result(PublicOffice.PRESIDENCIA, "NACIONAL", "NACIONAL", "PRELIMINAR")));

    assertThrows(VotacionesNotFoundException.class,
        () -> useCase.execute(new ConsultFinalResultsQuery(ELECTION_ID, "NACIONAL", "NACIONAL")));
  }
}

package com.sa.elecciones.votaciones.feat.consultpreliminaryresults.application;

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
class ConsultPreliminaryResultsUseCaseTest {
  @Mock private IElection electionService;
  @Mock private IElectionResultsRepository resultsRepository;
  @InjectMocks private ConsultPreliminaryResultsUseCase useCase;

  @Test
  void returnsPreliminaryResultsForTheRequestedScope() {
    when(electionService.findElectionById(ELECTION_ID))
        .thenReturn(Optional.of(election(ElectionState.CERRADA)));
    when(resultsRepository.findByElectionAndScope(ELECTION_ID, "MUNICIPAL", MUNICIPALITY_CODE))
        .thenReturn(List.of(result(PublicOffice.PRESIDENCIA, "MUNICIPAL", MUNICIPALITY_CODE, "PRELIMINAR"),
            result(PublicOffice.ALCALDIA, "MUNICIPAL", MUNICIPALITY_CODE, "PRELIMINAR")));

    ConsultPreliminaryResultsResult result = useCase.execute(
        new ConsultPreliminaryResultsQuery(ELECTION_ID, "municipal", MUNICIPALITY_CODE));

    assertEquals("PRELIMINAR", result.results().publicationState());
    assertEquals(2, result.results().results().size());
    assertEquals("MUNICIPAL", result.results().scope());
  }

  @Test
  void hidesResultsUntilTheyArePublished() {
    when(electionService.findElectionById(ELECTION_ID))
        .thenReturn(Optional.of(election(ElectionState.CERRADA)));
    when(resultsRepository.findByElectionAndScope(ELECTION_ID, "NACIONAL", "NACIONAL"))
        .thenReturn(List.of(result(PublicOffice.PRESIDENCIA, "NACIONAL", "NACIONAL", "SIN_PUBLICAR")));

    assertThrows(VotacionesNotFoundException.class,
        () -> useCase.execute(new ConsultPreliminaryResultsQuery(
            ELECTION_ID, "NACIONAL", "NACIONAL")));
  }

  @Test
  void rejectsUnknownScope() {
    when(electionService.findElectionById(ELECTION_ID))
        .thenReturn(Optional.of(election(ElectionState.CERRADA)));

    assertThrows(IllegalArgumentException.class,
        () -> useCase.execute(new ConsultPreliminaryResultsQuery(ELECTION_ID, "LOCAL", "x")));
  }
}

package com.sa.elecciones.votaciones.feat.closetally.application;

import static com.sa.elecciones.votaciones.VotacionesTestFixtures.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.sa.elecciones.elections.application.api.IElection;
import com.sa.elecciones.elections.application.model.ElectionData;
import com.sa.elecciones.elections.domain.ElectionState;
import com.sa.elecciones.elections.domain.PublicOffice;
import com.sa.elecciones.votaciones.application.exception.VotacionesConflictException;
import com.sa.elecciones.votaciones.application.model.BallotSelectionCountData;
import com.sa.elecciones.votaciones.application.model.ElectionResultData;
import com.sa.elecciones.votaciones.application.model.ElectionResultDetailData;
import com.sa.elecciones.votaciones.application.port.out.IElectionResultsRepository;
import com.sa.elecciones.votaciones.feat.closetally.application.port.out.ICloseAndTallyRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CloseAndTallyUseCaseTest {
  @Mock private IElection electionService;
  @Mock private ICloseAndTallyRepository tallyRepository;
  @Mock private IElectionResultsRepository resultsRepository;
  @InjectMocks private CloseAndTallyUseCase useCase;

  @Test
  void calculatesNationalDepartmentAndMunicipalResultsIncludingBlankVotes() {
    givenOpenElection();
    when(electionService.findStationsByElectionId(ELECTION_ID)).thenReturn(List.of(station()));
    when(electionService.findApprovedCandidaciesByElectionId(ELECTION_ID)).thenReturn(List.of(
        candidacy(201L, PublicOffice.PRESIDENCIA, null),
        candidacy(202L, PublicOffice.PRESIDENCIA, null),
        candidacy(203L, PublicOffice.ALCALDIA, MUNICIPALITY_CODE)));
    when(tallyRepository.findSelectionCounts(ELECTION_ID)).thenReturn(List.of(
        new BallotSelectionCountData(MUNICIPALITY_CODE, PublicOffice.PRESIDENCIA, 201L, false, 2),
        new BallotSelectionCountData(MUNICIPALITY_CODE, PublicOffice.PRESIDENCIA, 202L, false, 1),
        new BallotSelectionCountData(MUNICIPALITY_CODE, PublicOffice.PRESIDENCIA, null, true, 1),
        new BallotSelectionCountData(MUNICIPALITY_CODE, PublicOffice.ALCALDIA, 203L, false, 3),
        new BallotSelectionCountData(MUNICIPALITY_CODE, PublicOffice.ALCALDIA, null, true, 1)));
    when(tallyRepository.countAcceptedBallots(ELECTION_ID)).thenReturn(4L);
    when(tallyRepository.countAcceptedBallotsByMunicipality(ELECTION_ID, MUNICIPALITY_CODE))
        .thenReturn(4L);
    when(resultsRepository.countByElectionAndPublicationState(ELECTION_ID, "SIN_PUBLICAR"))
        .thenReturn(0L);
    when(resultsRepository.countByElectionAndPublicationState(ELECTION_ID, "PRELIMINAR"))
        .thenReturn(0L);
    when(resultsRepository.countByElectionAndPublicationState(ELECTION_ID, "DEFINITIVO"))
        .thenReturn(0L);

    CloseAndTallyResult result = useCase.execute(new CloseAndTallyCommand(ELECTION_ID, ELECTION_END));

    assertEquals(4, result.calculatedResults());
    ArgumentCaptor<List> resultCaptor = ArgumentCaptor.forClass(List.class);
    verify(resultsRepository).saveCalculatedResults(resultCaptor.capture());
    List<?> savedResults = resultCaptor.getValue();
    ElectionResultData national = findResult(savedResults, PublicOffice.PRESIDENCIA, "NACIONAL", "NACIONAL");
    assertEquals(4L, national.totalVotes());
    assertEquals(1L, national.blankVotes());
    assertEquals(new BigDecimal("25.00"), national.blankPercentage());
    assertEquals(new BigDecimal("50.00"), findDetail(national, 201L).percentage());
    assertEquals(new BigDecimal("25.00"), findDetail(national, 202L).percentage());
    ElectionResultData mayoral = findResult(savedResults, PublicOffice.ALCALDIA, "MUNICIPAL", MUNICIPALITY_CODE);
    assertEquals(3L, findDetail(mayoral, 203L).votes());
    assertEquals(new BigDecimal("75.00"), findDetail(mayoral, 203L).percentage());
    assertEquals("SIN_PUBLICAR", mayoral.publicationState());
    assertEquals(ELECTION_END, mayoral.calculatedAt());
  }

  @Test
  void rejectsTallyBeforeSubmittedClosingDate() {
    when(electionService.findElectionByIdForUpdate(ELECTION_ID))
        .thenReturn(Optional.of(election(ElectionState.ABIERTA)));

    assertThrows(VotacionesConflictException.class,
        () -> useCase.execute(new CloseAndTallyCommand(ELECTION_ID, ELECTION_END.minusSeconds(1))));

    verify(resultsRepository, never()).saveCalculatedResults(anyList());
  }

  @Test
  void refusesToCalculateResultsTwice() {
    givenOpenElection();
    when(resultsRepository.countByElectionAndPublicationState(ELECTION_ID, "SIN_PUBLICAR"))
        .thenReturn(1L);

    assertThrows(VotacionesConflictException.class,
        () -> useCase.execute(new CloseAndTallyCommand(ELECTION_ID, ELECTION_END)));

    verify(tallyRepository, never()).findSelectionCounts(ELECTION_ID);
  }

  private void givenOpenElection() {
    when(electionService.findElectionByIdForUpdate(ELECTION_ID))
        .thenReturn(Optional.of(election(ElectionState.ABIERTA)));
  }

  private ElectionResultData findResult(
      List<?> results, PublicOffice office, String scope, String scopeCode) {
    return results.stream()
        .map(ElectionResultData.class::cast)
        .filter(row -> row.publicOffice() == office)
        .filter(row -> scope.equals(row.scope()) && scopeCode.equals(row.scopeCode()))
        .findFirst()
        .orElseThrow();
  }

  private ElectionResultDetailData findDetail(ElectionResultData result, Long candidacyId) {
    return result.details().stream()
        .filter(detail -> candidacyId.equals(detail.candidacyId()))
        .findFirst()
        .orElseThrow();
  }
}

package com.sa.elecciones.votaciones.feat.consultparticipation.application;

import static com.sa.elecciones.votaciones.VotacionesTestFixtures.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import com.sa.elecciones.elections.application.api.IElection;
import com.sa.elecciones.elections.domain.ElectionState;
import com.sa.elecciones.votaciones.application.exception.VotacionesConflictException;
import com.sa.elecciones.votaciones.application.exception.VotacionesNotFoundException;
import com.sa.elecciones.votaciones.application.model.ParticipationCountData;
import com.sa.elecciones.votaciones.feat.consultparticipation.application.port.out.IConsultParticipationRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConsultParticipationUseCaseTest {
  @Mock private IElection electionService;
  @Mock private IConsultParticipationRepository repository;
  @InjectMocks private ConsultParticipationUseCase useCase;

  @Test
  void returnsNationalDepartmentAndMunicipalityRates() {
    givenElection(ElectionState.ABIERTA);
    when(electionService.findStationsByElectionId(ELECTION_ID)).thenReturn(List.of(
        station(30L, "01", "0101", "C-01"),
        station(31L, "01", "0102", "C-02"),
        station(32L, "02", "0201", "C-03")));
    when(repository.findParticipationCounts(ELECTION_ID)).thenReturn(List.of(
        new ParticipationCountData("01", "0101", 100, 25),
        new ParticipationCountData("01", "0102", 50, 30),
        new ParticipationCountData("02", "0201", 0, 0)));

    ConsultParticipationResult result = useCase.execute(
        new ConsultParticipationQuery(ELECTION_ID, null, null));

    ParticipationMetricData national = findMetric(result, "NACIONAL", "NACIONAL");
    assertEquals(150, national.registeredVoters());
    assertEquals(55, national.participants());
    assertEquals(new BigDecimal("36.67"), national.participationPercentage());
    assertEquals(new BigDecimal("63.33"), national.abstentionPercentage());
    ParticipationMetricData department = findMetric(result, "DEPARTAMENTAL", "01");
    assertEquals(150, department.registeredVoters());
    assertEquals(55, department.participants());
    assertEquals(6, result.metrics().size());
  }

  @Test
  void returnsFilteredMunicipalityStatisticsWithZeroRegistrations() {
    givenElection(ElectionState.CERRADA);
    when(electionService.findStationsByElectionId(ELECTION_ID))
        .thenReturn(List.of(station(30L, "01", "0101", "C-01")));
    when(repository.findParticipationCounts(ELECTION_ID)).thenReturn(List.of());

    ConsultParticipationResult result = useCase.execute(
        new ConsultParticipationQuery(ELECTION_ID, "01", "0101"));

    assertEquals(1, result.metrics().size());
    assertEquals("MUNICIPAL", result.metrics().get(0).scope());
    assertEquals(0, result.metrics().get(0).registeredVoters());
    assertEquals(BigDecimal.ZERO.setScale(2), result.metrics().get(0).participationPercentage());
  }

  @Test
  void rejectsDepartmentFilterThatDoesNotMatchMunicipality() {
    givenElection(ElectionState.ABIERTA);
    when(electionService.findStationsByElectionId(ELECTION_ID))
        .thenReturn(List.of(station(30L, "01", "0101", "C-01")));
    when(repository.findParticipationCounts(ELECTION_ID)).thenReturn(List.of());

    assertThrows(IllegalArgumentException.class,
        () -> useCase.execute(new ConsultParticipationQuery(ELECTION_ID, "02", "0101")));
  }

  @Test
  void doesNotExposeParticipationBeforeElectionOpens() {
    givenElection(ElectionState.PROGRAMADA);

    assertThrows(VotacionesConflictException.class,
        () -> useCase.execute(new ConsultParticipationQuery(ELECTION_ID, null, null)));
  }

  @Test
  void aggregatesDepartmentCountsAndCombinesDuplicateMunicipalityRows() {
    givenElection(ElectionState.PUBLICADA);
    when(electionService.findStationsByElectionId(ELECTION_ID)).thenReturn(List.of(
        station(30L, "01", "0101", "C-01"),
        station(31L, "01", "0102", "C-02")));
    when(repository.findParticipationCounts(ELECTION_ID)).thenReturn(List.of(
        new ParticipationCountData("01", "0101", 60, 15),
        new ParticipationCountData("01", "0101", 40, 10)));

    ConsultParticipationResult result = useCase.execute(
        new ConsultParticipationQuery(ELECTION_ID, " 01 ", null));

    ParticipationMetricData department = findMetric(result, "DEPARTAMENTAL", "01");
    ParticipationMetricData firstMunicipality = findMetric(result, "MUNICIPAL", "0101");
    ParticipationMetricData secondMunicipality = findMetric(result, "MUNICIPAL", "0102");
    assertEquals(100, department.registeredVoters());
    assertEquals(25, department.participants());
    assertEquals(100, firstMunicipality.registeredVoters());
    assertEquals(25, firstMunicipality.participants());
    assertEquals(0, secondMunicipality.registeredVoters());
  }

  @Test
  void rejectsMissingElectionAndUnknownTerritoryFilters() {
    assertThrows(IllegalArgumentException.class, () -> useCase.execute(null));
    assertThrows(IllegalArgumentException.class,
        () -> useCase.execute(new ConsultParticipationQuery(null, null, null)));

    when(electionService.findElectionById(ELECTION_ID)).thenReturn(Optional.empty());
    assertThrows(VotacionesNotFoundException.class,
        () -> useCase.execute(new ConsultParticipationQuery(ELECTION_ID, null, null)));

    givenElection(ElectionState.ABIERTA);
    when(electionService.findStationsByElectionId(ELECTION_ID)).thenReturn(List.of());
    when(repository.findParticipationCounts(ELECTION_ID)).thenReturn(List.of());
    assertThrows(VotacionesNotFoundException.class,
        () -> useCase.execute(new ConsultParticipationQuery(ELECTION_ID, null, "9999")));
    assertThrows(VotacionesNotFoundException.class,
        () -> useCase.execute(new ConsultParticipationQuery(ELECTION_ID, "99", null)));
  }

  private void givenElection(ElectionState state) {
    when(electionService.findElectionById(ELECTION_ID)).thenReturn(Optional.of(election(state)));
  }

  private ParticipationMetricData findMetric(
      ConsultParticipationResult result, String scope, String scopeCode) {
    return result.metrics().stream()
        .filter(metric -> scope.equals(metric.scope()) && scopeCode.equals(metric.scopeCode()))
        .findFirst()
        .orElseThrow();
  }
}

package com.sa.elecciones.votaciones.feat.consultelectoralroll.application;

import static com.sa.elecciones.votaciones.VotacionesTestFixtures.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import com.sa.elecciones.elections.application.api.IElection;
import com.sa.elecciones.votaciones.application.model.RegisterElectoralData;
import com.sa.elecciones.votaciones.feat.consultelectoralroll.application.port.out.IConsultElectoralRollRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConsultElectoralRollUseCaseTest {
  @Mock private IElection electionService;
  @Mock private IConsultElectoralRollRepository repository;
  @InjectMocks private ConsultElectoralRollUseCase useCase;

  @Test
  void filtersAndPaginatesRollAndCalculatesRemainingTableCapacity() {
    when(electionService.findElectionById(ELECTION_ID)).thenReturn(Optional.of(election(
        com.sa.elecciones.elections.domain.ElectionState.PROGRAMADA)));
    when(electionService.findStationsByElectionId(ELECTION_ID)).thenReturn(List.of(
        station(30L, "01", "0101", "C-01"),
        station(31L, "01", "0102", "C-02")));
    when(electionService.findTablesByElectionId(ELECTION_ID)).thenReturn(List.of(
        table(40L, 30L, 5), table(41L, 31L, 8)));
    when(repository.findRegistrationsByElectionId(ELECTION_ID)).thenReturn(List.of(
        new RegisterElectoralData(1L, ELECTION_ID, 7L, 40L, "01", "0101", true, REGISTERED_AT),
        new RegisterElectoralData(2L, ELECTION_ID, 8L, 40L, "01", "0101", true, REGISTERED_AT.plusMinutes(1)),
        new RegisterElectoralData(3L, ELECTION_ID, 9L, 41L, "01", "0102", true, REGISTERED_AT)));

    ConsultElectoralRollResult result = useCase.execute(new ConsultElectoralRollQuery(
        ELECTION_ID, "01", "0101", 30L, null, 0, 1));

    assertEquals(1, result.registrations().size());
    assertEquals(2, result.totalRegistrations());
    assertEquals(1, result.tables().size());
    ElectoralTableOccupancyData occupancy = result.tables().get(0);
    assertEquals(7L, occupancy.initialCapacity());
    assertEquals(2L, occupancy.occupied());
    assertEquals(5L, occupancy.available());
    assertEquals(new BigDecimal("28.57"), occupancy.occupancyPercentage());
  }

  @Test
  void rejectsInvalidPageSize() {
    assertThrows(IllegalArgumentException.class,
        () -> useCase.execute(new ConsultElectoralRollQuery(
            ELECTION_ID, null, null, null, null, 0, 101)));
  }
}

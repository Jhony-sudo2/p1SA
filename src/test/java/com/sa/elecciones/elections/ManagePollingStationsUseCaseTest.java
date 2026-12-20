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
import com.sa.elecciones.elections.application.model.PollingStationData;
import com.sa.elecciones.elections.application.port.out.ICandidacyRepository;
import com.sa.elecciones.elections.application.port.out.IElectoralTableRepository;
import com.sa.elecciones.elections.application.port.out.IElectionRepository;
import com.sa.elecciones.elections.application.port.out.IPollingStationRepository;
import com.sa.elecciones.elections.domain.ElectionState;
import com.sa.elecciones.elections.features.managepollingstations.application.ManagePollingStationsUseCase;
import com.sa.elecciones.elections.features.managepollingstations.application.PollingStationCommand;
import com.sa.elecciones.territories.application.api.Department;
import com.sa.elecciones.territories.application.api.ITerritoryService;
import com.sa.elecciones.territories.application.api.Municipality;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ManagePollingStationsUseCaseTest {
  @Mock private IElectionRepository electionRepository;
  @Mock private IPollingStationRepository stationRepository;
  @Mock private IElectoralTableRepository tableRepository;
  @Mock private ICandidacyRepository candidacyRepository;
  @Mock private ITerritoryService territoryService;

  @InjectMocks
  private ManagePollingStationsUseCase useCase;

  @Test
  void createUsesEvaluationDateAfterValidatingTerritory() {
    when(electionRepository.findElectionByCode(ELECTION_CODE))
        .thenReturn(java.util.Optional.of(election(ElectionState.CONFIGURACION)));
    when(territoryService.getMunicipalityById("0101"))
        .thenReturn(new Municipality("0101", "Central", "01"));
    when(territoryService.getDepartmentById("01")).thenReturn(new Department("01", "Central"));
    when(stationRepository.existsByElectionAndCode(1L, "CENTRO-02", null)).thenReturn(false);
    when(stationRepository.saveStation(any(PollingStationData.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));
    PollingStationCommand command = new PollingStationCommand(ELECTION_CODE, "CENTRO-02",
        "Escuela Nueva", "Avenida 1", "01", "0101", EVALUATION_DATE);

    useCase.create(command);

    ArgumentCaptor<PollingStationData> captor = ArgumentCaptor.forClass(PollingStationData.class);
    verify(stationRepository).saveStation(captor.capture());
    assertEquals(EVALUATION_DATE, captor.getValue().createdAt());
    assertEquals("0101", captor.getValue().municipalityCode());
    verify(territoryService).getDepartmentById("01");
  }

  @Test
  void createRejectsMunicipalityFromAnotherDepartment() {
    when(electionRepository.findElectionByCode(ELECTION_CODE))
        .thenReturn(java.util.Optional.of(election(ElectionState.CONFIGURACION)));
    when(territoryService.getMunicipalityById("0101"))
        .thenReturn(new Municipality("0101", "Central", "02"));
    PollingStationCommand command = new PollingStationCommand(ELECTION_CODE, "CENTRO-02",
        "Escuela Nueva", "Avenida 1", "01", "0101", EVALUATION_DATE);

    assertThrows(ElectionConflictException.class, () -> useCase.create(command));

    verify(stationRepository, never()).saveStation(any(PollingStationData.class));
  }
}

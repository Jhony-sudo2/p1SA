package com.sa.elecciones.elections;

import static com.sa.elecciones.elections.ElectionTestFixtures.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.sa.elecciones.elections.application.model.ElectoralTableData;
import com.sa.elecciones.elections.application.model.ElectionData;
import com.sa.elecciones.elections.application.model.PollingStationData;
import com.sa.elecciones.elections.application.port.out.IElectionRepository;
import com.sa.elecciones.elections.application.port.out.IPollingStationRepository;
import com.sa.elecciones.elections.domain.ElectionState;
import com.sa.elecciones.elections.features.managetables.application.ElectoralTableCommand;
import com.sa.elecciones.elections.features.managetables.application.ManageElectoralTablesUseCase;
import com.sa.elecciones.elections.features.managetables.application.port.out.IManageElectoralTablesRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ManageElectoralTablesUseCaseTest {
  @Mock private IElectionRepository electionRepository;
  @Mock private IPollingStationRepository stationRepository;
  @Mock private IManageElectoralTablesRepository tableRepository;

  @InjectMocks
  private ManageElectoralTablesUseCase useCase;

  @Test
  void createUsesEvaluationDateAndSavesPositiveCapacity() {
    when(stationRepository.findStationById(30L)).thenReturn(Optional.of(station()));
    when(electionRepository.findElectionById(1L)).thenReturn(Optional.of(election(ElectionState.CONFIGURACION)));
    when(tableRepository.existsByStationAndCode(30L, "MESA-02", null)).thenReturn(false);
    when(tableRepository.saveTable(any(ElectoralTableData.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    useCase.create(30L, new ElectoralTableCommand("MESA-02", 350, EVALUATION_DATE));

    ArgumentCaptor<ElectoralTableData> captor = ArgumentCaptor.forClass(ElectoralTableData.class);
    verify(tableRepository).saveTable(captor.capture());
    assertEquals(EVALUATION_DATE, captor.getValue().createdAt());
    assertEquals(350, captor.getValue().capacity());
  }

  @Test
  void createRejectsCapacityBelowOneWithoutSaving() {
    when(stationRepository.findStationById(30L)).thenReturn(Optional.of(station()));
    when(electionRepository.findElectionById(1L)).thenReturn(Optional.of(election(ElectionState.CONFIGURACION)));

    assertThrows(IllegalArgumentException.class,
        () -> useCase.create(30L, new ElectoralTableCommand("MESA-02", 0, EVALUATION_DATE)));

    verify(tableRepository, never()).saveTable(any(ElectoralTableData.class));
  }
}

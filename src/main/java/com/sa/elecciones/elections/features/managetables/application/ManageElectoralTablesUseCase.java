package com.sa.elecciones.elections.features.managetables.application;

import com.sa.elecciones.elections.application.exception.ElectionConflictException;
import com.sa.elecciones.elections.application.exception.ElectionNotFoundException;
import com.sa.elecciones.elections.application.model.ElectoralTableData;
import com.sa.elecciones.elections.application.model.ElectionData;
import com.sa.elecciones.elections.application.model.PollingStationData;
import com.sa.elecciones.elections.application.port.out.IElectionRepository;
import com.sa.elecciones.elections.application.port.out.IPollingStationRepository;
import com.sa.elecciones.elections.domain.ElectionState;
import com.sa.elecciones.elections.features.managetables.application.port.out.IManageElectoralTablesRepository;
import java.time.OffsetDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ManageElectoralTablesUseCase {
  private final IElectionRepository electionRepository;
  private final IPollingStationRepository stationRepository;
  private final IManageElectoralTablesRepository tableRepository;

  public ManageElectoralTablesUseCase(IElectionRepository electionRepository,
      IPollingStationRepository stationRepository, IManageElectoralTablesRepository tableRepository) {
    this.electionRepository = electionRepository;
    this.stationRepository = stationRepository;
    this.tableRepository = tableRepository;
  }

  @Transactional(readOnly = true)
  public ManageElectoralTablesResult list(Long stationId) {
    requireStation(stationId);
    return ManageElectoralTablesResult.forList(tableRepository.findTablesByStationId(stationId));
  }

  @Transactional
  public ManageElectoralTablesResult create(Long stationId, ElectoralTableCommand command) {
    PollingStationData station = requireConfigStation(stationId);
    validate(command);
    ensureUnique(stationId, command.code(), null);
    OffsetDateTime evaluationDate = command.evaluationDate();
    ElectoralTableData saved = tableRepository.saveTable(new ElectoralTableData(null, station.id(), station.code(),
        command.code().trim(), command.capacity(), evaluationDate, null));
    return ManageElectoralTablesResult.forTable(saved);
  }

  @Transactional
  public ManageElectoralTablesResult update(Long tableId, ElectoralTableCommand command) {
    ElectoralTableData current = tableRepository.findTableById(tableId)
        .orElseThrow(() -> new ElectionNotFoundException("Electoral table not found"));
    requireConfigStation(current.pollingStationId());
    validate(command);
    ensureUnique(current.pollingStationId(), command.code(), tableId);
    ElectoralTableData saved = tableRepository.saveTable(new ElectoralTableData(current.id(), current.pollingStationId(),
        current.stationCode(), command.code().trim(), command.capacity(), current.createdAt(),
        command.evaluationDate()));
    return ManageElectoralTablesResult.forTable(saved);
  }

  @Transactional
  public void delete(Long tableId) {
    ElectoralTableData current = tableRepository.findTableById(tableId)
        .orElseThrow(() -> new ElectionNotFoundException("Electoral table not found"));
    requireConfigStation(current.pollingStationId());
    tableRepository.deleteTableById(tableId);
  }

  private PollingStationData requireConfigStation(Long id) {
    PollingStationData station = requireStation(id);
    ElectionData election = electionRepository.findElectionById(station.electionId())
        .orElseThrow(() -> new ElectionNotFoundException("Election not found"));
    if (election.state() != ElectionState.CONFIGURACION) {
      throw new ElectionConflictException("Electoral tables can only change during CONFIGURACION");
    }
    return station;
  }

  private PollingStationData requireStation(Long id) {
    return stationRepository.findStationById(id)
        .orElseThrow(() -> new ElectionNotFoundException("Polling station not found"));
  }

  private void validate(ElectoralTableCommand command) {
    if (command.evaluationDate() == null || command.code() == null || command.code().isBlank()
        || command.code().trim().length() > 30) {
      throw new IllegalArgumentException("Table code is required and must be at most 30 characters");
    }
    if (command.capacity() == null || command.capacity() <= 0) {
      throw new IllegalArgumentException("Table capacity must be greater than zero");
    }
  }

  private void ensureUnique(Long stationId, String code, Long excludingId) {
    if (tableRepository.existsByStationAndCode(stationId, code, excludingId)) {
      throw new ElectionConflictException("Table code already exists in this polling station");
    }
  }
}

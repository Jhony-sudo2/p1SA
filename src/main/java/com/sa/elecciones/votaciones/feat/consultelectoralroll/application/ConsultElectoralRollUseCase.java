package com.sa.elecciones.votaciones.feat.consultelectoralroll.application;

import com.sa.elecciones.elections.application.api.IElection;
import com.sa.elecciones.elections.application.model.ElectoralTableData;
import com.sa.elecciones.elections.application.model.PollingStationData;
import com.sa.elecciones.votaciones.application.exception.VotacionesNotFoundException;
import com.sa.elecciones.votaciones.application.model.RegisterElectoralData;
import com.sa.elecciones.votaciones.feat.consultelectoralroll.application.port.out.IConsultElectoralRollRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ConsultElectoralRollUseCase {
  private final IElection electionService;
  private final IConsultElectoralRollRepository repository;

  public ConsultElectoralRollUseCase(
      IElection electionService, IConsultElectoralRollRepository repository) {
    this.electionService = electionService;
    this.repository = repository;
  }

  @Transactional(readOnly = true)
  public ConsultElectoralRollResult execute(ConsultElectoralRollQuery query) {
    if (query == null || query.electionId() == null) {
      throw new IllegalArgumentException("Election id is required");
    }
    if (query.page() < 0 || query.size() < 1 || query.size() > 100) {
      throw new IllegalArgumentException("Page must be non-negative and size must be between 1 and 100");
    }
    if (electionService.findElectionById(query.electionId()).isEmpty()) {
      throw new VotacionesNotFoundException("Election not found");
    }
    List<PollingStationData> stations = electionService.findStationsByElectionId(query.electionId());
    List<ElectoralTableData> tables = electionService.findTablesByElectionId(query.electionId());
    List<RegisterElectoralData> registrations = repository
        .findRegistrationsByElectionId(query.electionId());
    Map<Long, PollingStationData> stationById = new HashMap<>();
    for (PollingStationData station : stations) {
      stationById.put(station.id(), station);
    }
    Map<Long, ElectoralTableData> tableById = new HashMap<>();
    for (ElectoralTableData table : tables) {
      tableById.put(table.id(), table);
    }
    Map<Long, Long> occupiedByTable = new HashMap<>();
    for (RegisterElectoralData registration : registrations) {
      occupiedByTable.merge(registration.electoralTableId(), 1L, Long::sum);
    }
    List<ElectoralTableOccupancyData> occupancy = new ArrayList<>();
    for (ElectoralTableData table : tables) {
      PollingStationData station = stationById.get(table.pollingStationId());
      if (station == null || !matches(query, station, table)) {
        continue;
      }
      long occupied = occupiedByTable.getOrDefault(table.id(), 0L);
      long available = table.capacity();
      long initialCapacity = occupied + available;
      BigDecimal occupancyPercentage = initialCapacity == 0
          ? BigDecimal.ZERO.setScale(2)
          : BigDecimal.valueOf(occupied).multiply(BigDecimal.valueOf(100))
              .divide(BigDecimal.valueOf(initialCapacity), 2, RoundingMode.HALF_UP);
      occupancy.add(new ElectoralTableOccupancyData(
          table.id(), station.id(), station.code(), station.name(), station.departmentCode(),
          station.municipalityCode(), table.code(), initialCapacity, occupied, available,
          occupancyPercentage));
    }
    List<ElectoralRollEntryData> entries = registrations.stream()
        .filter(registration -> matches(query, registration))
        .map(registration -> toEntry(registration, tableById, stationById))
        .filter(entry -> entry != null)
        .filter(entry -> query.pollingStationId() == null
            || query.pollingStationId().equals(entry.pollingStationId()))
        .sorted(Comparator.comparing(ElectoralRollEntryData::registeredAt)
            .thenComparing(ElectoralRollEntryData::registrationId))
        .toList();
    long start = (long) query.page() * query.size();
    List<ElectoralRollEntryData> page = start >= entries.size()
        ? List.of()
        : entries.subList(Math.toIntExact(start), Math.min(entries.size(), Math.toIntExact(start) + query.size()));
    return new ConsultElectoralRollResult(
        query.electionId(), page, occupancy, query.page(), query.size(), entries.size());
  }

  private boolean matches(ConsultElectoralRollQuery query, PollingStationData station,
      ElectoralTableData table) {
    return (query.departmentCode() == null || query.departmentCode().isBlank()
            || query.departmentCode().trim().equals(station.departmentCode()))
        && (query.municipalityCode() == null || query.municipalityCode().isBlank()
            || query.municipalityCode().trim().equals(station.municipalityCode()))
        && (query.pollingStationId() == null || query.pollingStationId().equals(station.id()))
        && (query.electoralTableId() == null || query.electoralTableId().equals(table.id()));
  }

  private boolean matches(ConsultElectoralRollQuery query, RegisterElectoralData registration) {
    return (query.departmentCode() == null || query.departmentCode().isBlank()
            || query.departmentCode().trim().equals(registration.departmentCode()))
        && (query.municipalityCode() == null || query.municipalityCode().isBlank()
            || query.municipalityCode().trim().equals(registration.municipalityCode()))
        && (query.electoralTableId() == null
            || query.electoralTableId().equals(registration.electoralTableId()));
  }

  private ElectoralRollEntryData toEntry(
      RegisterElectoralData registration,
      Map<Long, ElectoralTableData> tableById,
      Map<Long, PollingStationData> stationById) {
    ElectoralTableData table = tableById.get(registration.electoralTableId());
    if (table == null) {
      return null;
    }
    PollingStationData station = stationById.get(table.pollingStationId());
    if (station == null) {
      return null;
    }
    return new ElectoralRollEntryData(
        registration.id(), registration.userId(), registration.departmentCode(),
        registration.municipalityCode(), station.id(), station.code(), station.name(), station.address(),
        table.id(), table.code(), registration.registeredAt());
  }
}

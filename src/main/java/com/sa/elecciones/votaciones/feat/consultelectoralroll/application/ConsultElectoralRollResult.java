package com.sa.elecciones.votaciones.feat.consultelectoralroll.application;

import java.util.List;

public record ConsultElectoralRollResult(
    Long electionId,
    List<ElectoralRollEntryData> registrations,
    List<ElectoralTableOccupancyData> tables,
    int page,
    int size,
    long totalRegistrations) {
  public ConsultElectoralRollResult {
    registrations = List.copyOf(registrations);
    tables = List.copyOf(tables);
  }
}

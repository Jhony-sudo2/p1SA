package com.sa.elecciones.votaciones.feat.consultelectoralroll.web;

import com.sa.elecciones.votaciones.feat.consultelectoralroll.application.ConsultElectoralRollQuery;
import com.sa.elecciones.votaciones.feat.consultelectoralroll.application.ConsultElectoralRollResult;

public final class Mapper {
  private Mapper() {}

  public static ConsultElectoralRollQuery toQuery(ConsultElectoralRollRequest request) {
    return new ConsultElectoralRollQuery(
        request.electionId(), request.departmentCode(), request.municipalityCode(),
        request.pollingStationId(), request.electoralTableId(), request.page(), request.size());
  }

  public static ConsultElectoralRollResponse toResponse(ConsultElectoralRollResult result) {
    return new ConsultElectoralRollResponse(
        result.electionId(),
        result.registrations().stream().map(entry ->
            new ConsultElectoralRollResponse.RegistrationEntry(
                entry.registrationId(), entry.userId(), entry.departmentCode(), entry.municipalityCode(),
                entry.pollingStationId(), entry.pollingStationCode(), entry.pollingStationName(),
                entry.address(), entry.electoralTableId(), entry.electoralTableCode(), entry.registeredAt()))
            .toList(),
        result.tables().stream().map(table ->
            new ConsultElectoralRollResponse.TableOccupancy(
                table.electoralTableId(), table.pollingStationId(), table.pollingStationCode(),
                table.pollingStationName(), table.departmentCode(), table.municipalityCode(),
                table.electoralTableCode(), table.initialCapacity(), table.occupied(),
                table.available(), table.occupancyPercentage()))
            .toList(),
        result.page(), result.size(), result.totalRegistrations());
  }
}

package com.sa.elecciones.votaciones.feat.consultelectoralroll.web;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public record ConsultElectoralRollResponse(
    Long electionId,
    List<RegistrationEntry> registrations,
    List<TableOccupancy> tables,
    int page,
    int size,
    long totalRegistrations) {
  public record RegistrationEntry(
      Long registrationId,
      Long userId,
      String departmentCode,
      String municipalityCode,
      Long pollingStationId,
      String pollingStationCode,
      String pollingStationName,
      String address,
      Long electoralTableId,
      String electoralTableCode,
      OffsetDateTime registeredAt) {}

  public record TableOccupancy(
      Long electoralTableId,
      Long pollingStationId,
      String pollingStationCode,
      String pollingStationName,
      String departmentCode,
      String municipalityCode,
      String electoralTableCode,
      long initialCapacity,
      long occupied,
      long available,
      BigDecimal occupancyPercentage) {}
}

package com.sa.elecciones.votaciones.feat.consultelectoralroll.application;

import java.time.OffsetDateTime;

public record ElectoralRollEntryData(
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

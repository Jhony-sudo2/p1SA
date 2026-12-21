package com.sa.elecciones.votaciones.feat.consultregistration.web;

import java.time.OffsetDateTime;

public record ConsultRegistrationResponse(
    Long electionId,
    String electionCode,
    String electionName,
    String departmentCode,
    String municipalityCode,
    String pollingStationCode,
    String pollingStationName,
    String address,
    String electoralTableCode,
    OffsetDateTime registeredAt) {}

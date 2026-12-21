package com.sa.elecciones.votaciones.feat.consultelectoralroll.web;

public record ConsultElectoralRollRequest(
    Long electionId,
    String departmentCode,
    String municipalityCode,
    Long pollingStationId,
    Long electoralTableId,
    int page,
    int size) {}

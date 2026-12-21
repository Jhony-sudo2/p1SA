package com.sa.elecciones.votaciones.feat.consultelectoralroll.application;

public record ConsultElectoralRollQuery(
    Long electionId,
    String departmentCode,
    String municipalityCode,
    Long pollingStationId,
    Long electoralTableId,
    int page,
    int size) {}

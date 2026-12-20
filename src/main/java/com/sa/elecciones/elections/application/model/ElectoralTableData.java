package com.sa.elecciones.elections.application.model;

import java.time.OffsetDateTime;

public record ElectoralTableData(
    Long id,
    Long pollingStationId,
    String stationCode,
    String code,
    Integer capacity,
    OffsetDateTime createdAt,
    OffsetDateTime updatedAt) {}

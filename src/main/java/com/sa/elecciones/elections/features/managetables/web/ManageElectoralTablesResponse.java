package com.sa.elecciones.elections.features.managetables.web;

import java.time.OffsetDateTime;

public record ManageElectoralTablesResponse(Long id, Long pollingStationId, String stationCode,
    String code, Integer capacity, OffsetDateTime createdAt, OffsetDateTime updatedAt) {}

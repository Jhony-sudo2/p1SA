package com.sa.elecciones.elections.application.model;

import java.time.OffsetDateTime;

public record PollingStationData(
    Long id,
    Long electionId,
    String electionCode,
    String code,
    String name,
    String address,
    String departmentCode,
    String municipalityCode,
    OffsetDateTime createdAt,
    OffsetDateTime updatedAt) {}

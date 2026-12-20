package com.sa.elecciones.elections.features.managepollingstations.web;

import java.time.OffsetDateTime;

public record ManagePollingStationsResponse(Long id, Long electionId, String electionCode,
    String code, String name, String address, String departmentCode, String municipalityCode,
    OffsetDateTime createdAt, OffsetDateTime updatedAt) {}

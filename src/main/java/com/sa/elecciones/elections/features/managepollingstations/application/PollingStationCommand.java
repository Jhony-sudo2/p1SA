package com.sa.elecciones.elections.features.managepollingstations.application;

import java.time.OffsetDateTime;

public record PollingStationCommand(String electionCode, String code, String name, String address,
    String departmentCode, String municipalityCode, OffsetDateTime evaluationDate) {}

package com.sa.elecciones.elections.features.managetables.application;

import java.time.OffsetDateTime;

public record ElectoralTableCommand(String code, Integer capacity, OffsetDateTime evaluationDate) {}

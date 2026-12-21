package com.sa.elecciones.votaciones.feat.closetally.application;

import java.time.OffsetDateTime;

public record CloseAndTallyResult(Long electionId, int calculatedResults, OffsetDateTime calculatedAt) {}

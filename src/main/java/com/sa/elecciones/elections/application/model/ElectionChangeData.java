package com.sa.elecciones.elections.application.model;

import com.sa.elecciones.elections.domain.ElectionState;
import java.time.OffsetDateTime;

public record ElectionChangeData(
    Long id,
    Long electionId,
    ElectionState previousState,
    ElectionState newState,
    Long changedByUserId,
    OffsetDateTime changedAt) {}

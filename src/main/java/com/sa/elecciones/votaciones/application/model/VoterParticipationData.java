package com.sa.elecciones.votaciones.application.model;

import java.time.OffsetDateTime;

public record VoterParticipationData(
    Long electionId,
    Long userId,
    Long electoralTableId,
    OffsetDateTime votedAt) {}

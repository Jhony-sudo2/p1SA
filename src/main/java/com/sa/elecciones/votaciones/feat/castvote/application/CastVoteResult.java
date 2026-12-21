package com.sa.elecciones.votaciones.feat.castvote.application;

import java.time.OffsetDateTime;

public record CastVoteResult(Long electionId, OffsetDateTime acceptedAt, boolean accepted) {}

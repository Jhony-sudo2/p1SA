package com.sa.elecciones.elections.features.reviewcandidacy.application;

import com.sa.elecciones.elections.domain.ReviewDecision;
import java.time.OffsetDateTime;

public record ReviewCandidacyCommand(Long candidacyId, Long reviewerId,
    ReviewDecision decision, String reason, OffsetDateTime evaluationDate) {}

package com.sa.elecciones.elections.features.reviewparty.application;

import com.sa.elecciones.elections.domain.ReviewDecision;
import java.time.OffsetDateTime;

public record ReviewPartyCommand(Long partyId, Long reviewerId, ReviewDecision decision, String reason,
    OffsetDateTime evaluationDate) {}

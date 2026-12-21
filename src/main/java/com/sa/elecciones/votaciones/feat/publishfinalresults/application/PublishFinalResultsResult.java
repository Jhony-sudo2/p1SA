package com.sa.elecciones.votaciones.feat.publishfinalresults.application;

import java.time.OffsetDateTime;

public record PublishFinalResultsResult(
    Long electionId, int publishedResultRows, OffsetDateTime publishedAt) {}

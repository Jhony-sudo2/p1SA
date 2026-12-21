package com.sa.elecciones.votaciones.feat.publishpreliminaryresults.application;

import java.time.OffsetDateTime;

public record PublishPreliminaryResultsResult(Long electionId, int publishedResultRows, OffsetDateTime publishedAt) {}

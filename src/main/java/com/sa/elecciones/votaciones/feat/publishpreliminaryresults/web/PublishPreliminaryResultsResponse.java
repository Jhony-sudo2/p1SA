package com.sa.elecciones.votaciones.feat.publishpreliminaryresults.web;

import java.time.OffsetDateTime;

public record PublishPreliminaryResultsResponse(
    Long electionId, String publicationState, int publishedResultRows, OffsetDateTime publishedAt) {}

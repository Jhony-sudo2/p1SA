package com.sa.elecciones.votaciones.feat.publishpreliminaryresults.application;

import java.time.OffsetDateTime;

public record PublishPreliminaryResultsCommand(Long electionId, OffsetDateTime publicationDate) {}

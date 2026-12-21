package com.sa.elecciones.votaciones.feat.publishfinalresults.application;

import java.time.OffsetDateTime;

public record PublishFinalResultsCommand(Long electionId, OffsetDateTime publicationDate) {}

package com.sa.elecciones.votaciones.feat.publishpreliminaryresults.web;

import jakarta.validation.constraints.NotNull;
import java.time.OffsetDateTime;

public record PublishPreliminaryResultsRequest(@NotNull OffsetDateTime publicationDate) {}

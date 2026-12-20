package com.sa.elecciones.elections.features.reviewparty.web;

import java.time.OffsetDateTime;

public record ReviewPartyResponse(Long id, Long electionId, String electionCode, String code,
    Long createdByUserId, String name, String acronym, String logoFileId,
    String documentationFileId, String phone, String state, OffsetDateTime createdAt,
    OffsetDateTime updatedAt) {}

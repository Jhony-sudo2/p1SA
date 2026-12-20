package com.sa.elecciones.elections.features.registerparty.web;

import java.time.OffsetDateTime;

public record RegisterPartyResponse(Long id, Long electionId, String electionCode, String code,
    Long createdByUserId, String name, String acronym, String logoFileId,
    String documentationFileId, String phone, String state, OffsetDateTime createdAt,
    OffsetDateTime updatedAt) {}

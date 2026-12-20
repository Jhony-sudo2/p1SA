package com.sa.elecciones.elections.application.model;

import com.sa.elecciones.elections.domain.PoliticalState;

public record ReviewCompleted(Long recipientUserId, String itemType, Long itemId,
    PoliticalState state, String reason, String publicMediaFileId) {}

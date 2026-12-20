package com.sa.elecciones.elections.features.correctparty.application;

import com.sa.elecciones.elections.application.model.UploadedFile;
import java.time.OffsetDateTime;

public record CorrectPartyCommand(Long partyId, Long representativeId, String name, String acronym,
    String phone, UploadedFile logo, UploadedFile documentation, OffsetDateTime evaluationDate) {}

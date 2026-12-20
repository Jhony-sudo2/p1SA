package com.sa.elecciones.elections.features.registerparty.application;

import com.sa.elecciones.elections.application.model.UploadedFile;
import java.time.OffsetDateTime;

public record RegisterPartyCommand(String electionCode, Long representativeId, String name,
    String acronym, String phone, UploadedFile logo, UploadedFile documentation,
    OffsetDateTime evaluationDate) {}

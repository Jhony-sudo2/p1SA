package com.sa.elecciones.elections.features.registercandidacy.application;

import com.sa.elecciones.elections.application.model.UploadedFile;
import com.sa.elecciones.elections.domain.PublicOffice;
import java.time.OffsetDateTime;

public record RegisterCandidacyCommand(String electionCode, Long representativeId,
    Long partyId, String candidateCui, PublicOffice publicOffice,
    String municipalityCode, UploadedFile photo, UploadedFile legalDocument,
    OffsetDateTime evaluationDate) {}

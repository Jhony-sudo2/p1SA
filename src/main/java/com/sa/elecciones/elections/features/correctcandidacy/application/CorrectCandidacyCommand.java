package com.sa.elecciones.elections.features.correctcandidacy.application;

import com.sa.elecciones.elections.application.model.UploadedFile;
import com.sa.elecciones.elections.domain.PublicOffice;
import java.time.OffsetDateTime;

public record CorrectCandidacyCommand(Long candidacyId, Long representativeId,
    String candidateCui, PublicOffice publicOffice,
    String municipalityCode, UploadedFile photo, UploadedFile legalDocument,
    OffsetDateTime evaluationDate) {}

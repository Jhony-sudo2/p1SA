package com.sa.elecciones.elections.features.correctcandidacy.web;

import com.sa.elecciones.elections.application.model.CandidacyData;
import com.sa.elecciones.elections.application.model.UploadedFile;
import com.sa.elecciones.elections.features.correctcandidacy.application.CorrectCandidacyCommand;
import com.sa.elecciones.elections.features.correctcandidacy.application.CorrectCandidacyResult;
import java.io.IOException;
import org.springframework.web.multipart.MultipartFile;

public final class Mapper {
  private Mapper() {}

  public static CorrectCandidacyCommand toCommand(Long candidacyId, Long representativeId,
      CorrectCandidacyRequest request) {
    return new CorrectCandidacyCommand(candidacyId, representativeId, request.candidateCui(),
        request.publicOffice(), request.municipalityCode(), upload(request.photo()),
        upload(request.legalDocument()), request.evaluationDate());
  }

  public static CorrectCandidacyResponse toResponse(CorrectCandidacyResult result) {
    CandidacyData candidacy = result.candidacy();
    return new CorrectCandidacyResponse(candidacy.id(), candidacy.electionId(), candidacy.electionCode(),
        candidacy.politicalPartyId(), candidacy.partyCode(), candidacy.createdByUserId(),
        candidacy.candidateCui(), candidacy.publicOffice().name(), candidacy.municipalityCode(),
        candidacy.photoFileId(), candidacy.legalDocumentFileId(), candidacy.state().name(),
        candidacy.createdAt(), candidacy.updatedAt());
  }

  private static UploadedFile upload(MultipartFile file) {
    if (file == null || file.isEmpty()) {
      return null;
    }
    try {
      return new UploadedFile(file.getOriginalFilename(), file.getContentType(), file.getBytes());
    } catch (IOException exception) {
      throw new IllegalArgumentException("Could not read uploaded file", exception);
    }
  }
}

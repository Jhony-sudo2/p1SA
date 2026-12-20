package com.sa.elecciones.elections.features.registercandidacy.web;

import com.sa.elecciones.elections.application.model.CandidacyData;
import com.sa.elecciones.elections.application.model.UploadedFile;
import com.sa.elecciones.elections.features.registercandidacy.application.RegisterCandidacyCommand;
import com.sa.elecciones.elections.features.registercandidacy.application.RegisterCandidacyResult;
import java.io.IOException;
import org.springframework.web.multipart.MultipartFile;

public final class Mapper {
  private Mapper() {}

  public static RegisterCandidacyCommand toCommand(String electionCode, Long representativeId,
      Long partyId, RegisterCandidacyRequest request) {
    return new RegisterCandidacyCommand(electionCode, representativeId, partyId,
        request.candidateCui(), request.publicOffice(), request.municipalityCode(),
        upload(request.photo()), upload(request.legalDocument()), request.evaluationDate());
  }

  public static RegisterCandidacyResponse toResponse(RegisterCandidacyResult result) {
    CandidacyData candidacy = result.candidacy();
    return new RegisterCandidacyResponse(candidacy.id(), candidacy.electionId(), candidacy.electionCode(),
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

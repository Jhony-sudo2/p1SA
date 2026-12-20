package com.sa.elecciones.elections.features.correctparty.web;

import com.sa.elecciones.elections.application.model.PartyData;
import com.sa.elecciones.elections.application.model.UploadedFile;
import com.sa.elecciones.elections.features.correctparty.application.CorrectPartyCommand;
import com.sa.elecciones.elections.features.correctparty.application.CorrectPartyResult;
import java.io.IOException;
import org.springframework.web.multipart.MultipartFile;

public final class Mapper {
  private Mapper() {}

  public static CorrectPartyCommand toCommand(Long partyId, Long representativeId,
      CorrectPartyRequest request) {
    return new CorrectPartyCommand(partyId, representativeId, request.name(), request.acronym(),
        request.phone(), upload(request.logo()), upload(request.documentation()), request.evaluationDate());
  }

  public static CorrectPartyResponse toResponse(CorrectPartyResult result) {
    PartyData party = result.party();
    return new CorrectPartyResponse(party.id(), party.electionId(), party.electionCode(), party.code(),
        party.createdByUserId(), party.name(), party.acronym(), party.logoFileId(),
        party.documentationFileId(), party.phone(), party.state().name(), party.createdAt(),
        party.updatedAt());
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

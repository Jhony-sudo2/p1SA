package com.sa.elecciones.elections.features.consultcatalog.web;

import java.time.OffsetDateTime;
import java.util.List;

public record ConsultElectionCatalogResponse(PageResponse<PartyResponse> parties,
    PageResponse<CandidacyResponse> candidacies) {
  public record PageResponse<T>(List<T> content, int page, int size, long totalElements) {}

  public record PartyResponse(Long id, Long electionId, String electionCode, String code,
      Long createdByUserId, String name, String acronym, String logoFileId,
      String documentationFileId, String phone, String state, OffsetDateTime createdAt,
      OffsetDateTime updatedAt) {}

  public record CandidacyResponse(Long id, Long electionId, String electionCode, Long politicalPartyId,
      String partyCode, Long createdByUserId, String candidateCui, String publicOffice,
      String municipalityCode, String photoFileId, String legalDocumentFileId, String state,
      OffsetDateTime createdAt, OffsetDateTime updatedAt) {}
}

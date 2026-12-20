package com.sa.elecciones.elections.features.consultcatalog.web;

import com.sa.elecciones.elections.application.model.CandidacyData;
import com.sa.elecciones.elections.application.model.ElectionCatalogData;
import com.sa.elecciones.elections.application.model.PageData;
import com.sa.elecciones.elections.application.model.PartyData;
import com.sa.elecciones.elections.features.consultcatalog.application.ConsultElectionCatalogQuery;
import com.sa.elecciones.elections.features.consultcatalog.application.ConsultElectionCatalogResult;
import java.util.List;
import java.util.function.Function;

public final class Mapper {
  private Mapper() {}

  public static ConsultElectionCatalogQuery toQuery(ConsultElectionCatalogRequest request) {
    return new ConsultElectionCatalogQuery(request.electionCode(), request.state(), request.office(),
        request.municipalityCode(), request.page(), request.size(), request.userId(), request.roles());
  }

  public static ConsultElectionCatalogResponse toResponse(ConsultElectionCatalogResult result) {
    ElectionCatalogData catalog = result.catalog();
    return new ConsultElectionCatalogResponse(page(catalog.parties(), Mapper::toPartyResponse),
        page(catalog.candidacies(), Mapper::toCandidacyResponse));
  }

  private static <A, B> ConsultElectionCatalogResponse.PageResponse<B> page(
      PageData<A> data, Function<A, B> mapper) {
    return new ConsultElectionCatalogResponse.PageResponse<>(data.content().stream().map(mapper).toList(),
        data.page(), data.size(), data.totalElements());
  }

  private static ConsultElectionCatalogResponse.PartyResponse toPartyResponse(PartyData data) {
    return new ConsultElectionCatalogResponse.PartyResponse(data.id(), data.electionId(),
        data.electionCode(), data.code(), data.createdByUserId(), data.name(), data.acronym(),
        data.logoFileId(), data.documentationFileId(), data.phone(), data.state().name(),
        data.createdAt(), data.updatedAt());
  }

  private static ConsultElectionCatalogResponse.CandidacyResponse toCandidacyResponse(CandidacyData data) {
    return new ConsultElectionCatalogResponse.CandidacyResponse(data.id(), data.electionId(),
        data.electionCode(), data.politicalPartyId(), data.partyCode(), data.createdByUserId(),
        data.candidateCui(), data.publicOffice().name(), data.municipalityCode(), data.photoFileId(),
        data.legalDocumentFileId(), data.state().name(), data.createdAt(), data.updatedAt());
  }
}

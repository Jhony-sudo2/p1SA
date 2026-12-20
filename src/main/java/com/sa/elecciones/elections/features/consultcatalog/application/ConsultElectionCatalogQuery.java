package com.sa.elecciones.elections.features.consultcatalog.application;

import java.util.List;

public record ConsultElectionCatalogQuery(String electionCode, String state, String office,
    String municipalityCode, int page, int size, Long userId, List<String> roles) {
  public ConsultElectionCatalogQuery {
    roles = roles == null ? List.of() : List.copyOf(roles);
  }
}

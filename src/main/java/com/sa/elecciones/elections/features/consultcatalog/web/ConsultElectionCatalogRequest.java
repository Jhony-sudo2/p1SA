package com.sa.elecciones.elections.features.consultcatalog.web;

import java.util.List;

public record ConsultElectionCatalogRequest(String electionCode, String state, String office,
    String municipalityCode, int page, int size, Long userId, List<String> roles) {}

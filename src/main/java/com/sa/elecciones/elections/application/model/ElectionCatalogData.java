package com.sa.elecciones.elections.application.model;

public record ElectionCatalogData(PageData<PartyData> parties,
    PageData<CandidacyData> candidacies) {}

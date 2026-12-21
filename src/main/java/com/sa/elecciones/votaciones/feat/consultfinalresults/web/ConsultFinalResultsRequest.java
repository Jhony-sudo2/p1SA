package com.sa.elecciones.votaciones.feat.consultfinalresults.web;

public record ConsultFinalResultsRequest(
    Long electionId, String scope, String scopeCode, String format) {}

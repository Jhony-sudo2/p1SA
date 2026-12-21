package com.sa.elecciones.votaciones.feat.castvote.application;

public record VoteSelectionCommand(String publicOffice, Long candidacyId, Boolean blank) {}

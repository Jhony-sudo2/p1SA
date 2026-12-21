package com.sa.elecciones.votaciones.application.model;

import com.sa.elecciones.elections.domain.PublicOffice;

public record BallotSelectionData(
    PublicOffice publicOffice,
    Long candidacyId,
    boolean blank) {}

package com.sa.elecciones.votaciones.application.model;

import java.math.BigDecimal;

public record ElectionResultDetailData(
    Long candidacyId,
    long votes,
    BigDecimal percentage) {}

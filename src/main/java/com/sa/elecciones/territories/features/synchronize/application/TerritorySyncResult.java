package com.sa.elecciones.territories.features.synchronize.application;

import java.time.Instant;

public record TerritorySyncResult(
    int departmentCount,
    int municipalityCount,
    Instant synchronizedAt) {}
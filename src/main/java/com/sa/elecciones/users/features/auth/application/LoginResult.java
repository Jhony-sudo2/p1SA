package com.sa.elecciones.users.features.auth.application;

import java.time.Instant;

public record LoginResult(
    String jwtToken,
    Instant expiresAt,
    Long userId,
    String cui,
    String email,
    String name,
    String lastName) {}
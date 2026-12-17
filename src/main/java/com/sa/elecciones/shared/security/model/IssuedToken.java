package com.sa.elecciones.shared.security.model;

import java.time.Instant;

public record IssuedToken(String value, Instant expiresAt) {}
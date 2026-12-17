package com.sa.elecciones.shared.security.model;

import java.util.List;

public record VerifiedToken(
    Long userId, String authType, String serviceName, List<String> roles) {
  public VerifiedToken {
    roles = List.copyOf(roles);
  }

  public boolean isServiceToken() {
    return "SERVICE".equals(authType);
  }
}
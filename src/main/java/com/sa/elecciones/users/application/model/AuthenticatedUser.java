package com.sa.elecciones.users.application.model;

import java.util.List;

public record AuthenticatedUser(
    Long id,
    String cui,
    String email,
    String name,
    String lastName,
    List<String> authorities) {
  public AuthenticatedUser {
    authorities = List.copyOf(authorities);
  }
}
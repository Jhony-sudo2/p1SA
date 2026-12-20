package com.sa.elecciones.users.features.getprofile.application;

public record ProfileResult(
    Long userId,
    String cui,
    String name,
    String lastName,
    String email
) {
    
}

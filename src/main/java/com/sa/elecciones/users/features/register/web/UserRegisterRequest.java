package com.sa.elecciones.users.features.register.web;

import jakarta.validation.constraints.NotBlank;

public record UserRegisterRequest(
    @NotBlank(message = "CUI is required")
    String cui,
    @NotBlank(message = "Email is required")
    String email,
    @NotBlank(message = "Password is required")
    String password
) {
    
}

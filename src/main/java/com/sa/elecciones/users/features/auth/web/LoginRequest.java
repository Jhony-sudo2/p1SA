package com.sa.elecciones.users.features.auth.web;

import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
    @NotBlank(message = "CUI is required") String cui,
    @NotBlank(message = "Password is required") 
    @Size(min = 8, message = "Password must be at least 8 characters long")
    String password
) {
    
}

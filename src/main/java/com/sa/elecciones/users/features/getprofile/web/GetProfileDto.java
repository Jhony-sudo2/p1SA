package com.sa.elecciones.users.features.getprofile.web;

import jakarta.validation.constraints.NotBlank;

public class GetProfileDto {
    public record GetProfileRequest(
        @NotBlank(message = "userId is required")
        String userId
    ) {}

    public record GetProfileResponse(
        Long userId,
        String cui,
        String name,
        String lastName,
        String email
    ) {}
}

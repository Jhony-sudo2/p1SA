package com.sa.elecciones.users.features.getprofile.web;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RestController;

import com.sa.elecciones.shared.errors.InvalidUserException;
import com.sa.elecciones.users.features.getprofile.application.GetProfielUseCase;
import com.sa.elecciones.users.features.getprofile.application.ProfileResult;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@Tag(name = "Usuarios", description = "Consulta de información de usuario")
public class GetProfileEndPoint {
    private final GetProfielUseCase getProfileUseCase;

    public GetProfileEndPoint(GetProfielUseCase getProfileUseCase) {
        this.getProfileUseCase = getProfileUseCase;
    }

    @GetMapping("/v1/users/profile")
    @Operation(summary = "Consultar el perfil propio",
        description = "El identificador del usuario se obtiene del token Bearer.",
        security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Perfil consultado"),
        @ApiResponse(responseCode = "401", description = "Token ausente o inválido")
    })
    public ResponseEntity<GetProfileDto.GetProfileResponse> getProfile(
            @Parameter(hidden = true)
            @RequestAttribute(name = "userId", required = false) Long userId) {

        if (userId == null) {
            throw new InvalidUserException("A user token is required");
        }

        ProfileResult result = getProfileUseCase.execute(userId);
        return ResponseEntity.ok(Mapper.toResponse(result));
    }
}

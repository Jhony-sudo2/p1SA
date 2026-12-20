package com.sa.elecciones.users.features.getprofile.web;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RestController;

import com.sa.elecciones.shared.errors.InvalidUserException;
import com.sa.elecciones.users.features.getprofile.application.GetProfielUseCase;
import com.sa.elecciones.users.features.getprofile.application.GetProfileQuery;
import com.sa.elecciones.users.features.getprofile.application.ProfileResult;

@RestController
public class GetProfileEndPoint {
    private final GetProfielUseCase getProfileUseCase;

    public GetProfileEndPoint(GetProfielUseCase getProfileUseCase) {
        this.getProfileUseCase = getProfileUseCase;
    }

    @GetMapping("/v1/users/profile")
    public ResponseEntity<GetProfileDto.GetProfileResponse> getProfile(
            @RequestAttribute(name = "userId", required = false) Long userId) {

        if (userId == null) {
            throw new InvalidUserException("A user token is required");
        }

        ProfileResult result = getProfileUseCase.execute(userId);
        return ResponseEntity.ok(Mapper.toResponse(result));
    }
}

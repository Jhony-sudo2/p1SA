package com.sa.elecciones.users.features.getprofile.application;

import org.springframework.stereotype.Service;

import com.sa.elecciones.users.domain.User;
import com.sa.elecciones.users.features.getprofile.application.port.out.IGerProfileRepository;

@Service
public class GetProfielUseCase {
    private final IGerProfileRepository gerProfileRepository;
    public GetProfielUseCase(IGerProfileRepository gerProfileRepository) {
        this.gerProfileRepository = gerProfileRepository;
    }

    public ProfileResult execute(Long userId) {
        User user = gerProfileRepository.getProfile(userId);
        return new ProfileResult(userId, user.cui(), user.name(), user.lastName(), user.email());
    }
}

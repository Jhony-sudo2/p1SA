package com.sa.elecciones.users.features.getprofile.application.port.out;

import com.sa.elecciones.users.domain.User;

public interface IGerProfileRepository {
    User getProfile(Long userId);
}

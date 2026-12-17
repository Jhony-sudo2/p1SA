package com.sa.elecciones.users.application.port.out;

import com.sa.elecciones.users.domain.User;

public interface IUserRepository {
    User save(User user);
    boolean existsByCui(String cui);
    boolean existsByEmail(String email);
}

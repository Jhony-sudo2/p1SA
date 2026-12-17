package com.sa.elecciones.users.application.port.out;

import java.util.Optional;

import com.sa.elecciones.users.domain.User;

public interface IUserRepository {
    User save(User user);
    Optional<User> findById(String id);
    Optional<User> findByCui(String cui);
    boolean existsByCui(String cui);
    boolean existsByEmail(String email);
}

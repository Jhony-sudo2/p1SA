package com.sa.elecciones.users.application.api;

import java.util.Optional;

public interface IUserLookUp {
    boolean existsByCui(String cui);
    boolean existsById(Long id);
    Optional<String> findEmailById(Long id);
}

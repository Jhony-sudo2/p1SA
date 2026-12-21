package com.sa.elecciones.users.application.api;

import java.util.Optional;

import com.sa.elecciones.users.application.model.UserModel;

public interface IUserLookUp {
    boolean existsByCui(String cui);
    boolean existsById(Long id);
    Optional<String> findEmailById(Long id);
    Optional<UserModel> findById(Long id);
}

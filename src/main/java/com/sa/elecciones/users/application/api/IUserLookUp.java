package com.sa.elecciones.users.application.api;

public interface IUserLookUp {
    boolean existsByCui(String cui);
    boolean existsById(Long id);
}

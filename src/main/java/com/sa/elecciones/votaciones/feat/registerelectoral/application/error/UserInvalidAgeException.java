package com.sa.elecciones.votaciones.feat.registerelectoral.application.error;

public class UserInvalidAgeException extends RuntimeException {
    public UserInvalidAgeException(Long userId) {
        super("El usuario con el ID: " + userId + " no cumple con la edad mínima requerida para el registro electoral.");
    }
    
}

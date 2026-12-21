package com.sa.elecciones.votaciones.feat.registerelectoral.application.error;

public class UserNotFoundForRegistrationException extends RuntimeException {
    public UserNotFoundForRegistrationException(Long userId) {
        super("No se encontró un usuario con el ID: " + userId + " para el registro electoral.");
    }
    
}

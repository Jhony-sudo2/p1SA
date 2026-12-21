package com.sa.elecciones.votaciones.feat.registerelectoral.application.error;

public class ElectionInvalidStateForRegistrationException extends RuntimeException {

    public ElectionInvalidStateForRegistrationException(Long electionId) {
        super("La elección con ID " + electionId + " no está en un estado válido para el registro electoral.");
    }
    
}

package com.sa.elecciones.votaciones.feat.registerelectoral.application.error;

public class CitizenNotFoundForRegistrationException extends RuntimeException {
  public CitizenNotFoundForRegistrationException(Long userId) {
    super("RENAP no encontró los datos del ciudadano asociado al usuario con ID: " + userId);
  }
}

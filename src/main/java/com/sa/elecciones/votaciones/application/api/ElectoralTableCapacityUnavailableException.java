package com.sa.elecciones.votaciones.application.api;

public class ElectoralTableCapacityUnavailableException extends RuntimeException {
  public ElectoralTableCapacityUnavailableException(Long electoralTableId) {
    super("La mesa electoral con ID " + electoralTableId + " ya no tiene cupo disponible.");
  }
}

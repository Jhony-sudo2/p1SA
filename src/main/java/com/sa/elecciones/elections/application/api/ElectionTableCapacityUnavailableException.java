package com.sa.elecciones.elections.application.api;

public class ElectionTableCapacityUnavailableException extends RuntimeException {
  public ElectionTableCapacityUnavailableException(Long electoralTableId) {
    super("La mesa electoral con ID " + electoralTableId + " ya no tiene cupo disponible.");
  }
}

package com.sa.elecciones.votaciones.application.exception;

public class VotacionesNotFoundException extends RuntimeException {
  public VotacionesNotFoundException(String message) {
    super(message);
  }
}

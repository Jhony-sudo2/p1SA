package com.sa.elecciones.votaciones.application.exception;

public class VotacionesForbiddenException extends RuntimeException {
  public VotacionesForbiddenException(String message) {
    super(message);
  }
}

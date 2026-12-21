package com.sa.elecciones.votaciones.application.exception;

public class VotacionesConflictException extends RuntimeException {
  public VotacionesConflictException(String message) {
    super(message);
  }
}

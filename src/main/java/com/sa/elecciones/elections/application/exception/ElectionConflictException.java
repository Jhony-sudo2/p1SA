package com.sa.elecciones.elections.application.exception;

public class ElectionConflictException extends RuntimeException {
  public ElectionConflictException(String message) {
    super(message);
  }
}

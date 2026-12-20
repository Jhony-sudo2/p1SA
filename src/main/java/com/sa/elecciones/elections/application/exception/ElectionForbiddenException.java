package com.sa.elecciones.elections.application.exception;

public class ElectionForbiddenException extends RuntimeException {
  public ElectionForbiddenException(String message) {
    super(message);
  }
}

package com.sa.elecciones.elections.application.exception;

public class ElectionNotFoundException extends RuntimeException {
  public ElectionNotFoundException(String message) {
    super(message);
  }
}

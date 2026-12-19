package com.sa.elecciones.territories.application.exception;

public class TerritoryNotFoundException extends RuntimeException {
  public TerritoryNotFoundException(String message) {
    super(message);
  }
}
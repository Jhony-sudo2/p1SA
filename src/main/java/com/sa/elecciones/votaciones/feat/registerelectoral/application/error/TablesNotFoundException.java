package com.sa.elecciones.votaciones.feat.registerelectoral.application.error;

public class TablesNotFoundException extends RuntimeException {
  public TablesNotFoundException(Long electionId, String municipalityCode) {
    super(String.format(
        "No hay mesas con cupo disponible para la elección con ID %d y el municipio %s",
        electionId,
        municipalityCode));
  }
}

package com.sa.elecciones.votaciones.infrastructure.persistence;

public interface RegisteredParticipationProjection {
  String getDepartmentCode();

  String getMunicipalityCode();

  Long getRegisteredVoters();

  Long getParticipants();
}

package com.sa.elecciones.elections.features.createelection.application.port.out;

public interface ICreateElectionRepository {
  boolean existsElectionByCode(String code);

  boolean existsUnpublishedElection();
}

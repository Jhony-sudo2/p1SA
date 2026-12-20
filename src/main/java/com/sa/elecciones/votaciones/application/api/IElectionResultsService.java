package com.sa.elecciones.votaciones.application.api;

public interface IElectionResultsService {
  void closeAndTally(Long electionId);

  void publishFinalResults(Long electionId);
}

package com.sa.elecciones.elections.features.changeelectionstate.application.port.out;

public interface IElectionResultsPort {
  void closeAndTally(Long electionId);

  void publishFinalResults(Long electionId);
}

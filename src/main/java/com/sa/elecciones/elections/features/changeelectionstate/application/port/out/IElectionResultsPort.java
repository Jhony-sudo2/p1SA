package com.sa.elecciones.elections.features.changeelectionstate.application.port.out;

import java.time.OffsetDateTime;

public interface IElectionResultsPort {
  void closeAndTally(Long electionId, OffsetDateTime evaluationDate);

  void publishFinalResults(Long electionId, OffsetDateTime publicationDate);
}

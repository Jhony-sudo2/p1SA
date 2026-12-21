package com.sa.elecciones.votaciones.application.api;

import java.time.OffsetDateTime;

public interface IElectionResultsService {
  void closeAndTally(Long electionId, OffsetDateTime evaluationDate);

  void publishFinalResults(Long electionId, OffsetDateTime publicationDate);
}

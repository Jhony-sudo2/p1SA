package com.sa.elecciones.elections.infrastructure.results;

import com.sa.elecciones.elections.application.exception.ResultsModuleUnavailableException;
import com.sa.elecciones.elections.features.changeelectionstate.application.port.out.IElectionResultsPort;
import com.sa.elecciones.votaciones.application.api.IElectionResultsService;
import java.time.OffsetDateTime;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Component;

@Component
public class ElectionResultsAdapter implements IElectionResultsPort {
  private final ObjectProvider<IElectionResultsService> resultsServiceProvider;

  public ElectionResultsAdapter(ObjectProvider<IElectionResultsService> resultsServiceProvider) {
    this.resultsServiceProvider = resultsServiceProvider;
  }

  @Override
  public void closeAndTally(Long electionId, OffsetDateTime evaluationDate) {
    IElectionResultsService service = resultsServiceProvider.getIfAvailable();
    if (service == null) {
      throw new ResultsModuleUnavailableException(
          "The Votaciones module must provide election close and tally before an election can be closed");
    }
    service.closeAndTally(electionId, evaluationDate);
  }

  @Override
  public void publishFinalResults(Long electionId, OffsetDateTime publicationDate) {
    IElectionResultsService service = resultsServiceProvider.getIfAvailable();
    if (service == null) {
      throw new ResultsModuleUnavailableException(
          "The Votaciones module must provide preliminary results before final publication");
    }
    service.publishFinalResults(electionId, publicationDate);
  }
}

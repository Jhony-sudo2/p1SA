package com.sa.elecciones.votaciones.infrastructure.results;

import static com.sa.elecciones.votaciones.VotacionesTestFixtures.*;
import static org.mockito.Mockito.verify;

import com.sa.elecciones.votaciones.feat.closetally.application.CloseAndTallyCommand;
import com.sa.elecciones.votaciones.feat.closetally.application.CloseAndTallyUseCase;
import com.sa.elecciones.votaciones.feat.publishfinalresults.application.PublishFinalResultsCommand;
import com.sa.elecciones.votaciones.feat.publishfinalresults.application.PublishFinalResultsUseCase;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ElectionResultsServiceTest {
  @Mock private CloseAndTallyUseCase closeAndTallyUseCase;
  @Mock private PublishFinalResultsUseCase publishFinalResultsUseCase;
  @InjectMocks private ElectionResultsService service;

  @Test
  void delegatesElectionClosingToTallyUseCaseWithSubmittedDate() {
    service.closeAndTally(ELECTION_ID, ELECTION_END);

    verify(closeAndTallyUseCase).execute(new CloseAndTallyCommand(ELECTION_ID, ELECTION_END));
  }

  @Test
  void delegatesFinalPublicationWithSubmittedDate() {
    service.publishFinalResults(ELECTION_ID, ELECTION_END);

    verify(publishFinalResultsUseCase)
        .execute(new PublishFinalResultsCommand(ELECTION_ID, ELECTION_END));
  }
}

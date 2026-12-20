package com.sa.elecciones.elections;

import static com.sa.elecciones.elections.ElectionTestFixtures.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.sa.elecciones.elections.application.model.PartyData;
import com.sa.elecciones.elections.application.model.ReviewCompleted;
import com.sa.elecciones.elections.application.model.ReviewHistoryData;
import com.sa.elecciones.elections.application.port.out.IElectionRepository;
import com.sa.elecciones.elections.application.port.out.IPartyRepository;
import com.sa.elecciones.elections.application.port.out.IReviewCompletionPort;
import com.sa.elecciones.elections.application.port.out.IReviewHistoryRepository;
import com.sa.elecciones.elections.domain.ElectionState;
import com.sa.elecciones.elections.domain.PoliticalState;
import com.sa.elecciones.elections.domain.ReviewDecision;
import com.sa.elecciones.elections.features.reviewparty.application.ReviewPartyCommand;
import com.sa.elecciones.elections.features.reviewparty.application.ReviewPartyResult;
import com.sa.elecciones.elections.features.reviewparty.application.ReviewPartyUseCase;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ReviewPartyUseCaseTest {
  @Mock private IPartyRepository partyRepository;
  @Mock private IElectionRepository electionRepository;
  @Mock private IReviewHistoryRepository historyRepository;
  @Mock private IReviewCompletionPort reviewCompletionPort;

  @InjectMocks
  private ReviewPartyUseCase useCase;

  @BeforeEach
  void setUp() {
    lenient().when(partyRepository.findPartyById(10L)).thenReturn(Optional.of(party(PoliticalState.PENDIENTE)));
    lenient().when(electionRepository.findElectionById(1L)).thenReturn(Optional.of(election(ElectionState.CONFIGURACION)));
    lenient().when(partyRepository.saveParty(any(PartyData.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));
    lenient().when(historyRepository.saveReviewHistory(any(ReviewHistoryData.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));
  }

  @Test
  void approvalUpdatesPartyHistoryAndPublishesCompletion() {
    ReviewPartyCommand command = new ReviewPartyCommand(10L, 99L, ReviewDecision.APROBAR, null,
        EVALUATION_DATE);

    ReviewPartyResult result = useCase.execute(command);

    assertEquals(PoliticalState.APROBADO, result.party().state());
    assertEquals(EVALUATION_DATE, result.party().updatedAt());
    ArgumentCaptor<ReviewHistoryData> historyCaptor = ArgumentCaptor.forClass(ReviewHistoryData.class);
    verify(historyRepository).saveReviewHistory(historyCaptor.capture());
    assertEquals(EVALUATION_DATE, historyCaptor.getValue().reviewedAt());
    assertEquals(PoliticalState.APROBADO, historyCaptor.getValue().newState());
    ArgumentCaptor<ReviewCompleted> completionCaptor = ArgumentCaptor.forClass(ReviewCompleted.class);
    verify(reviewCompletionPort).publish(completionCaptor.capture());
    assertEquals("PARTY", completionCaptor.getValue().itemType());
    assertEquals(PoliticalState.APROBADO, completionCaptor.getValue().state());
  }

  @Test
  void observingWithoutAReasonDoesNotSaveOrNotify() {
    ReviewPartyCommand command = new ReviewPartyCommand(10L, 99L, ReviewDecision.OBSERVAR, " ",
        EVALUATION_DATE);

    assertThrows(IllegalArgumentException.class, () -> useCase.execute(command));

    verify(partyRepository, never()).saveParty(any(PartyData.class));
    verify(historyRepository, never()).saveReviewHistory(any(ReviewHistoryData.class));
    verify(reviewCompletionPort, never()).publish(any(ReviewCompleted.class));
  }
}

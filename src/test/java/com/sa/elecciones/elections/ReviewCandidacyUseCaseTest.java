package com.sa.elecciones.elections;

import static com.sa.elecciones.elections.ElectionTestFixtures.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.sa.elecciones.elections.application.model.CandidacyData;
import com.sa.elecciones.elections.application.model.ReviewCompleted;
import com.sa.elecciones.elections.application.model.ReviewHistoryData;
import com.sa.elecciones.elections.application.port.out.ICandidacyRepository;
import com.sa.elecciones.elections.application.port.out.IElectionRepository;
import com.sa.elecciones.elections.application.port.out.IReviewCompletionPort;
import com.sa.elecciones.elections.application.port.out.IReviewHistoryRepository;
import com.sa.elecciones.elections.domain.ElectionState;
import com.sa.elecciones.elections.domain.PoliticalState;
import com.sa.elecciones.elections.domain.ReviewDecision;
import com.sa.elecciones.elections.features.reviewcandidacy.application.ReviewCandidacyCommand;
import com.sa.elecciones.elections.features.reviewcandidacy.application.ReviewCandidacyResult;
import com.sa.elecciones.elections.features.reviewcandidacy.application.ReviewCandidacyUseCase;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ReviewCandidacyUseCaseTest {
  @Mock private ICandidacyRepository candidacyRepository;
  @Mock private IElectionRepository electionRepository;
  @Mock private IReviewHistoryRepository historyRepository;
  @Mock private IReviewCompletionPort reviewCompletionPort;

  @InjectMocks
  private ReviewCandidacyUseCase useCase;

  @BeforeEach
  void setUp() {
    lenient().when(candidacyRepository.findCandidacyById(20L))
        .thenReturn(Optional.of(candidacy(PoliticalState.PENDIENTE)));
    lenient().when(electionRepository.findElectionById(1L))
        .thenReturn(Optional.of(election(ElectionState.CONFIGURACION)));
    lenient().when(candidacyRepository.saveCandidacy(any(CandidacyData.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));
    lenient().when(historyRepository.saveReviewHistory(any(ReviewHistoryData.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));
  }

  @Test
  void approvalUpdatesCandidacyHistoryAndNotification() {
    ReviewCandidacyCommand command = new ReviewCandidacyCommand(20L, 99L, ReviewDecision.APROBAR,
        null, EVALUATION_DATE);

    ReviewCandidacyResult result = useCase.execute(command);

    assertEquals(PoliticalState.APROBADO, result.candidacy().state());
    assertEquals(EVALUATION_DATE, result.candidacy().updatedAt());
    ArgumentCaptor<ReviewHistoryData> historyCaptor = ArgumentCaptor.forClass(ReviewHistoryData.class);
    verify(historyRepository).saveReviewHistory(historyCaptor.capture());
    assertEquals(EVALUATION_DATE, historyCaptor.getValue().reviewedAt());
    assertEquals(20L, historyCaptor.getValue().candidacyId());
    ArgumentCaptor<ReviewCompleted> completionCaptor = ArgumentCaptor.forClass(ReviewCompleted.class);
    verify(reviewCompletionPort).publish(completionCaptor.capture());
    assertEquals("CANDIDACY", completionCaptor.getValue().itemType());
    assertEquals(PoliticalState.APROBADO, completionCaptor.getValue().state());
  }

  @Test
  void rejectingWithoutAReasonDoesNotPersistOrNotify() {
    ReviewCandidacyCommand command = new ReviewCandidacyCommand(20L, 99L, ReviewDecision.RECHAZAR,
        null, EVALUATION_DATE);

    assertThrows(IllegalArgumentException.class, () -> useCase.execute(command));

    verify(candidacyRepository, never()).saveCandidacy(any(CandidacyData.class));
    verify(historyRepository, never()).saveReviewHistory(any(ReviewHistoryData.class));
    verify(reviewCompletionPort, never()).publish(any(ReviewCompleted.class));
  }
}

package com.sa.elecciones.elections;

import static com.sa.elecciones.elections.ElectionTestFixtures.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

import com.sa.elecciones.elections.application.model.CandidacyTrackingData;
import com.sa.elecciones.elections.application.model.PartyTrackingData;
import com.sa.elecciones.elections.application.model.ReviewHistoryData;
import com.sa.elecciones.elections.application.port.out.ICandidacyRepository;
import com.sa.elecciones.elections.application.port.out.IPartyRepository;
import com.sa.elecciones.elections.domain.PoliticalState;
import com.sa.elecciones.elections.features.trackcandidacy.application.TrackCandidacyResult;
import com.sa.elecciones.elections.features.trackcandidacy.application.TrackCandidacyUseCase;
import com.sa.elecciones.elections.features.trackcandidacy.application.port.out.ITrackCandidacyRepository;
import com.sa.elecciones.elections.features.trackparty.application.TrackPartyResult;
import com.sa.elecciones.elections.features.trackparty.application.TrackPartyUseCase;
import com.sa.elecciones.elections.features.trackparty.application.port.out.ITrackPartyRepository;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TrackUseCasesTest {
  @Mock private IPartyRepository partyRepository;
  @Mock private ICandidacyRepository candidacyRepository;
  @Mock private ITrackPartyRepository trackPartyRepository;
  @Mock private ITrackCandidacyRepository trackCandidacyRepository;

  @InjectMocks
  private TrackPartyUseCase trackPartyUseCase;

  @InjectMocks
  private TrackCandidacyUseCase trackCandidacyUseCase;

  @Test
  void trackPartyCombinesOwnedPartiesAndReviewHistory() {
    ReviewHistoryData history = new ReviewHistoryData(50L, 10L, null, PoliticalState.PENDIENTE,
        PoliticalState.APROBADO, null, 99L, EVALUATION_DATE);
    when(partyRepository.findPartiesByOwner(7L)).thenReturn(List.of(party(PoliticalState.APROBADO)));
    when(trackPartyRepository.findReviewHistoryByPartyId(10L)).thenReturn(List.of(history));

    TrackPartyResult result = trackPartyUseCase.execute(7L);

    PartyTrackingData trackedParty = result.parties().get(0);
    assertEquals(1, result.parties().size());
    assertEquals(10L, trackedParty.party().id());
    assertEquals(history, trackedParty.reviewHistory().get(0));
  }

  @Test
  void trackCandidacyCombinesOwnedCandidaciesAndReviewHistory() {
    ReviewHistoryData history = new ReviewHistoryData(51L, null, 20L, PoliticalState.PENDIENTE,
        PoliticalState.OBSERVADO, "Missing document", 99L, EVALUATION_DATE);
    when(candidacyRepository.findCandidaciesByOwner(7L))
        .thenReturn(List.of(candidacy(PoliticalState.OBSERVADO)));
    when(trackCandidacyRepository.findReviewHistoryByCandidacyId(20L)).thenReturn(List.of(history));

    TrackCandidacyResult result = trackCandidacyUseCase.execute(7L);

    CandidacyTrackingData trackedCandidacy = result.candidacies().get(0);
    assertEquals(1, result.candidacies().size());
    assertEquals(20L, trackedCandidacy.candidacy().id());
    assertEquals(history, trackedCandidacy.reviewHistory().get(0));
  }
}

package com.sa.elecciones.votaciones.infrastructure.persistence;

import static com.sa.elecciones.votaciones.VotacionesTestFixtures.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.sa.elecciones.elections.domain.PublicOffice;
import com.sa.elecciones.votaciones.application.model.BallotSelectionData;
import com.sa.elecciones.votaciones.application.model.VoterParticipationData;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class VotacionesPersistenceAdapterTest {
  @Mock private ElectoralRegistrationJpaRepository registrations;
  @Mock private VoterParticipationJpaRepository participation;
  @Mock private BallotJpaRepository ballots;
  @Mock private BallotSelectionJpaRepository selections;

  @Test
  void persistsParticipationSeparatelyFromAnonymousBallot() throws NoSuchFieldException {
    VotacionesPersistenceAdapter adapter = adapter();
    VoterParticipationData participationData =
        new VoterParticipationData(ELECTION_ID, USER_ID, TABLE_ID, VOTE_DATE);
    List<BallotSelectionData> selectionData = List.of(
        new BallotSelectionData(PublicOffice.PRESIDENCIA, 201L, false),
        new BallotSelectionData(PublicOffice.ALCALDIA, null, true));

    adapter.saveParticipationAndAnonymousBallot(
        participationData, MUNICIPALITY_CODE, selectionData);

    ArgumentCaptor<VoterParticipationJpaEntity> participationCaptor =
        ArgumentCaptor.forClass(VoterParticipationJpaEntity.class);
    ArgumentCaptor<BallotJpaEntity> ballotCaptor = ArgumentCaptor.forClass(BallotJpaEntity.class);
    verify(participation).saveAndFlush(participationCaptor.capture());
    verify(ballots).saveAndFlush(ballotCaptor.capture());
    assertEquals(USER_ID, participationCaptor.getValue().getUserId());
    assertEquals(TABLE_ID, participationCaptor.getValue().getElectoralTableId());
    assertEquals(ELECTION_ID, ballotCaptor.getValue().getElectionId());
    assertEquals(MUNICIPALITY_CODE, ballotCaptor.getValue().getMunicipalityCode());
    assertEquals(2, ballotCaptor.getValue().getSelections().size());
    assertFalse(hasField(BallotJpaEntity.class, "userId"));
    assertFalse(hasField(BallotJpaEntity.class, "electoralTableId"));
    assertTrue(hasField(BallotJpaEntity.class, "ballotToken"));
  }

  @Test
  void mapsSelectionCountsToApplicationData() {
    VotacionesPersistenceAdapter adapter = adapter();
    BallotSelectionTallyProjection projection = org.mockito.Mockito.mock(
        BallotSelectionTallyProjection.class);
    when(projection.getMunicipalityCode()).thenReturn(MUNICIPALITY_CODE);
    when(projection.getPublicOffice()).thenReturn("PRESIDENCIA");
    when(projection.getCandidacyId()).thenReturn(201L);
    when(projection.getBlank()).thenReturn(false);
    when(projection.getVoteCount()).thenReturn(3L);
    when(selections.tallyByElectionId(ELECTION_ID)).thenReturn(List.of(projection));

    List<com.sa.elecciones.votaciones.application.model.BallotSelectionCountData> result =
        adapter.findSelectionCounts(ELECTION_ID);

    assertEquals(1, result.size());
    assertEquals(PublicOffice.PRESIDENCIA, result.get(0).publicOffice());
    assertEquals(201L, result.get(0).candidacyId());
    assertEquals(3L, result.get(0).votes());
  }

  private VotacionesPersistenceAdapter adapter() {
    return new VotacionesPersistenceAdapter(registrations, participation, ballots, selections);
  }

  private boolean hasField(Class<?> type, String fieldName) {
    try {
      type.getDeclaredField(fieldName);
      return true;
    } catch (NoSuchFieldException exception) {
      return false;
    }
  }
}

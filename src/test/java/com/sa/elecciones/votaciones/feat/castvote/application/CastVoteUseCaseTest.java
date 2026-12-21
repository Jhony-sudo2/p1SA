package com.sa.elecciones.votaciones.feat.castvote.application;

import static com.sa.elecciones.votaciones.VotacionesTestFixtures.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.sa.elecciones.elections.application.api.IElection;
import com.sa.elecciones.elections.domain.ElectionState;
import com.sa.elecciones.elections.domain.PublicOffice;
import com.sa.elecciones.votaciones.application.exception.VotacionesConflictException;
import com.sa.elecciones.votaciones.application.model.BallotSelectionData;
import com.sa.elecciones.votaciones.application.model.VoterParticipationData;
import com.sa.elecciones.votaciones.application.port.out.IRegistrationQueryRepository;
import com.sa.elecciones.votaciones.feat.castvote.application.port.out.ICastVoteRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CastVoteUseCaseTest {
  @Mock private IElection electionService;
  @Mock private IRegistrationQueryRepository registrationRepository;
  @Mock private ICastVoteRepository voteRepository;
  @InjectMocks private CastVoteUseCase useCase;

  @Test
  void savesOneParticipationAndAnAnonymousBallotIncludingBlankSelections() {
    givenVoterCanVote();
    CastVoteCommand command = command(List.of(
        new VoteSelectionCommand("PRESIDENCIA", 201L, false),
        new VoteSelectionCommand("ALCALDIA", null, true)));

    CastVoteResult result = useCase.execute(command);

    assertTrue(result.accepted());
    assertEquals(VOTE_DATE, result.acceptedAt());
    ArgumentCaptor<VoterParticipationData> participationCaptor =
        ArgumentCaptor.forClass(VoterParticipationData.class);
    ArgumentCaptor<List> selectionCaptor = ArgumentCaptor.forClass(List.class);
    verify(voteRepository).saveParticipationAndAnonymousBallot(
        participationCaptor.capture(), eq(MUNICIPALITY_CODE), selectionCaptor.capture());
    assertEquals(USER_ID, participationCaptor.getValue().userId());
    assertEquals(TABLE_ID, participationCaptor.getValue().electoralTableId());
    assertEquals(VOTE_DATE, participationCaptor.getValue().votedAt());
    List<?> savedSelections = selectionCaptor.getValue();
    assertEquals(2, savedSelections.size());
    BallotSelectionData blankSelection = (BallotSelectionData) savedSelections.get(1);
    assertEquals(PublicOffice.ALCALDIA, blankSelection.publicOffice());
    assertTrue(blankSelection.blank());
    assertTrue(blankSelection.candidacyId() == null);
  }

  @Test
  void rejectsVotesBeforeTheElectionStarts() {
    givenElectionOpen();
    CastVoteCommand command = new CastVoteCommand(
        ELECTION_ID, USER_ID, ELECTION_START.minusSeconds(1), validSelections());

    assertThrows(VotacionesConflictException.class, () -> useCase.execute(command));

    verify(voteRepository, never()).saveParticipationAndAnonymousBallot(
        org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.anyString(), anyList());
  }

  @Test
  void rejectsVotesAtTheElectionEnd() {
    givenElectionOpen();
    CastVoteCommand command = new CastVoteCommand(ELECTION_ID, USER_ID, ELECTION_END, validSelections());

    assertThrows(VotacionesConflictException.class, () -> useCase.execute(command));

    verify(voteRepository, never()).saveParticipationAndAnonymousBallot(
        org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.anyString(), anyList());
  }

  @Test
  void rejectsVotingWhenElectionIsClosed() {
    when(electionService.findElectionByIdForUpdate(ELECTION_ID))
        .thenReturn(Optional.of(election(ElectionState.CERRADA)));

    assertThrows(VotacionesConflictException.class,
        () -> useCase.execute(new CastVoteCommand(ELECTION_ID, USER_ID, VOTE_DATE, validSelections())));

    verify(registrationRepository, never()).findByElectionIdAndUserId(ELECTION_ID, USER_ID);
  }

  @Test
  void rejectsVoterWithoutRegistration() {
    when(electionService.findElectionByIdForUpdate(ELECTION_ID))
        .thenReturn(Optional.of(election(ElectionState.ABIERTA)));
    when(registrationRepository.findByElectionIdAndUserId(ELECTION_ID, USER_ID))
        .thenReturn(Optional.empty());

    assertThrows(VotacionesConflictException.class,
        () -> useCase.execute(new CastVoteCommand(ELECTION_ID, USER_ID, VOTE_DATE, validSelections())));

    verify(voteRepository, never()).hasVoterParticipated(ELECTION_ID, USER_ID);
  }

  @Test
  void rejectsSecondVoteForTheSameElection() {
    when(electionService.findElectionByIdForUpdate(ELECTION_ID))
        .thenReturn(Optional.of(election(ElectionState.ABIERTA)));
    when(registrationRepository.findByElectionIdAndUserId(ELECTION_ID, USER_ID))
        .thenReturn(Optional.of(registration()));
    when(voteRepository.hasVoterParticipated(ELECTION_ID, USER_ID)).thenReturn(true);

    assertThrows(VotacionesConflictException.class,
        () -> useCase.execute(new CastVoteCommand(ELECTION_ID, USER_ID, VOTE_DATE, validSelections())));

    verify(voteRepository, never()).saveParticipationAndAnonymousBallot(
        org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.anyString(), anyList());
  }

  @Test
  void requiresOneSelectionForEachOffice() {
    givenVoterRegisteredAndHasNotVoted();
    CastVoteCommand command = command(List.of(new VoteSelectionCommand("PRESIDENCIA", 201L, false)));

    assertThrows(IllegalArgumentException.class, () -> useCase.execute(command));
  }

  @Test
  void rejectsCandidacyThatBelongsToAnotherOffice() {
    givenVoterCanVote();
    CastVoteCommand command = command(List.of(
        new VoteSelectionCommand("PRESIDENCIA", 202L, false),
        new VoteSelectionCommand("ALCALDIA", 203L, false)));

    assertThrows(VotacionesConflictException.class, () -> useCase.execute(command));
  }

  @Test
  void rejectsMayoralCandidacyOutsideTheVotersMunicipality() {
    givenVoterCanVote();
    CastVoteCommand command = command(List.of(
        new VoteSelectionCommand("PRESIDENCIA", 201L, false),
        new VoteSelectionCommand("ALCALDIA", 204L, false)));

    assertThrows(VotacionesConflictException.class, () -> useCase.execute(command));
  }

  @Test
  void rejectsBlankSelectionThatIncludesACandidacy() {
    givenVoterCanVote();
    CastVoteCommand command = command(List.of(
        new VoteSelectionCommand("PRESIDENCIA", 201L, false),
        new VoteSelectionCommand("ALCALDIA", 202L, true)));

    assertThrows(IllegalArgumentException.class, () -> useCase.execute(command));
  }

  private void givenVoterCanVote() {
    givenVoterRegisteredAndHasNotVoted();
    when(electionService.findApprovedCandidaciesByElectionId(ELECTION_ID)).thenReturn(List.of(
        candidacy(201L, PublicOffice.PRESIDENCIA, null),
        candidacy(202L, PublicOffice.ALCALDIA, MUNICIPALITY_CODE),
        candidacy(203L, PublicOffice.PRESIDENCIA, null),
        candidacy(204L, PublicOffice.ALCALDIA, "0201")));
  }

  private void givenElectionOpen() {
    when(electionService.findElectionByIdForUpdate(ELECTION_ID))
        .thenReturn(Optional.of(election(ElectionState.ABIERTA)));
  }

  private void givenVoterRegisteredAndHasNotVoted() {
    givenElectionOpen();
    when(registrationRepository.findByElectionIdAndUserId(ELECTION_ID, USER_ID))
        .thenReturn(Optional.of(registration()));
    when(voteRepository.hasVoterParticipated(ELECTION_ID, USER_ID)).thenReturn(false);
  }

  private CastVoteCommand command(List<VoteSelectionCommand> selections) {
    return new CastVoteCommand(ELECTION_ID, USER_ID, VOTE_DATE, selections);
  }

  private List<VoteSelectionCommand> validSelections() {
    return List.of(
        new VoteSelectionCommand("PRESIDENCIA", 201L, false),
        new VoteSelectionCommand("ALCALDIA", 202L, false));
  }
}

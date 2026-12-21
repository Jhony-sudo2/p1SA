package com.sa.elecciones.votaciones.feat.consultballot.application;

import static com.sa.elecciones.votaciones.VotacionesTestFixtures.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import com.sa.elecciones.elections.application.api.IElection;
import com.sa.elecciones.elections.domain.ElectionState;
import com.sa.elecciones.elections.domain.PublicOffice;
import com.sa.elecciones.votaciones.application.exception.VotacionesConflictException;
import com.sa.elecciones.votaciones.application.exception.VotacionesNotFoundException;
import com.sa.elecciones.votaciones.application.port.out.IRegistrationQueryRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConsultBallotUseCaseTest {
  @Mock private IElection electionService;
  @Mock private IRegistrationQueryRepository registrationRepository;
  @InjectMocks private ConsultBallotUseCase useCase;

  @Test
  void returnsPresidentialCandidatesAndOnlyTheVotersMunicipalCandidates() {
    when(electionService.findElectionById(ELECTION_ID))
        .thenReturn(Optional.of(election(ElectionState.ABIERTA)));
    when(registrationRepository.findByElectionIdAndUserId(ELECTION_ID, USER_ID))
        .thenReturn(Optional.of(registration()));
    when(electionService.findApprovedCandidaciesByElectionId(ELECTION_ID)).thenReturn(List.of(
        candidacy(201L, PublicOffice.PRESIDENCIA, null),
        candidacy(202L, PublicOffice.ALCALDIA, MUNICIPALITY_CODE),
        candidacy(203L, PublicOffice.ALCALDIA, "0201")));

    ConsultBallotResult result = useCase.execute(new ConsultBallotQuery(ELECTION_ID, USER_ID));

    assertEquals(1, result.presidentialCandidates().size());
    assertEquals(201L, result.presidentialCandidates().get(0).id());
    assertEquals(1, result.mayoralCandidates().size());
    assertEquals(202L, result.mayoralCandidates().get(0).id());
    assertEquals(MUNICIPALITY_CODE, result.municipalityCode());
  }

  @Test
  void rejectsCitizensWithoutRegistration() {
    when(electionService.findElectionById(ELECTION_ID))
        .thenReturn(Optional.of(election(ElectionState.ABIERTA)));
    when(registrationRepository.findByElectionIdAndUserId(ELECTION_ID, USER_ID))
        .thenReturn(Optional.empty());

    assertThrows(VotacionesConflictException.class,
        () -> useCase.execute(new ConsultBallotQuery(ELECTION_ID, USER_ID)));
  }

  @Test
  void rejectsMissingElection() {
    when(electionService.findElectionById(ELECTION_ID)).thenReturn(Optional.empty());

    assertThrows(VotacionesNotFoundException.class,
        () -> useCase.execute(new ConsultBallotQuery(ELECTION_ID, USER_ID)));
  }

  @Test
  void rejectsBallotWhenOneOfThePublicOfficesHasNoApprovedCandidate() {
    when(electionService.findElectionById(ELECTION_ID))
        .thenReturn(Optional.of(election(ElectionState.PROGRAMADA)));
    when(registrationRepository.findByElectionIdAndUserId(ELECTION_ID, USER_ID))
        .thenReturn(Optional.of(registration()));
    when(electionService.findApprovedCandidaciesByElectionId(ELECTION_ID))
        .thenReturn(List.of(candidacy(201L, PublicOffice.PRESIDENCIA, null)));

    assertThrows(VotacionesConflictException.class,
        () -> useCase.execute(new ConsultBallotQuery(ELECTION_ID, USER_ID)));
  }
}

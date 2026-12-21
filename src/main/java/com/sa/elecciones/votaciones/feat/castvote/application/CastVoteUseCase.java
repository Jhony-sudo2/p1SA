package com.sa.elecciones.votaciones.feat.castvote.application;

import com.sa.elecciones.elections.application.api.IElection;
import com.sa.elecciones.elections.application.model.CandidacyData;
import com.sa.elecciones.elections.application.model.ElectionData;
import com.sa.elecciones.elections.domain.ElectionState;
import com.sa.elecciones.elections.domain.PublicOffice;
import com.sa.elecciones.votaciones.application.exception.VotacionesConflictException;
import com.sa.elecciones.votaciones.application.exception.VotacionesNotFoundException;
import com.sa.elecciones.votaciones.application.model.BallotSelectionData;
import com.sa.elecciones.votaciones.application.model.RegisterElectoralData;
import com.sa.elecciones.votaciones.application.model.VoterParticipationData;
import com.sa.elecciones.votaciones.application.port.out.IRegistrationQueryRepository;
import com.sa.elecciones.votaciones.feat.castvote.application.port.out.ICastVoteRepository;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CastVoteUseCase {
  private final IElection electionService;
  private final IRegistrationQueryRepository registrationRepository;
  private final ICastVoteRepository voteRepository;

  public CastVoteUseCase(
      IElection electionService,
      IRegistrationQueryRepository registrationRepository,
      ICastVoteRepository voteRepository) {
    this.electionService = electionService;
    this.registrationRepository = registrationRepository;
    this.voteRepository = voteRepository;
  }

  @Transactional
  public CastVoteResult execute(CastVoteCommand command) {
    if (command == null || command.electionId() == null || command.userId() == null
        || command.evaluationDate() == null) {
      throw new IllegalArgumentException("Election, authenticated user and evaluation date are required");
    }
    ElectionData election = electionService.findElectionByIdForUpdate(command.electionId())
        .orElseThrow(() -> new VotacionesNotFoundException("Election not found"));
    if (election.state() != ElectionState.ABIERTA) {
      throw new VotacionesConflictException("Election is not open for voting");
    }
    if (command.evaluationDate().isBefore(election.startDate())
        || !command.evaluationDate().isBefore(election.endDate())) {
      throw new VotacionesConflictException("Evaluation date is outside the voting period");
    }
    RegisterElectoralData registration = registrationRepository
        .findByElectionIdAndUserId(command.electionId(), command.userId())
        .orElseThrow(() -> new VotacionesConflictException("Voter is not registered for this election"));
    if (voteRepository.hasVoterParticipated(command.electionId(), command.userId())) {
      throw new VotacionesConflictException("The voter has already voted in this election");
    }

    Map<PublicOffice, BallotSelectionData> selections = validateSelections(
        command.selections(), registration, election.id());
    VoterParticipationData participation = new VoterParticipationData(
        election.id(), command.userId(), registration.electoralTableId(), command.evaluationDate());
    voteRepository.saveParticipationAndAnonymousBallot(
        participation, registration.municipalityCode(), List.copyOf(selections.values()));
    return new CastVoteResult(election.id(), command.evaluationDate(), true);
  }

  private Map<PublicOffice, BallotSelectionData> validateSelections(
      List<VoteSelectionCommand> requestedSelections,
      RegisterElectoralData registration,
      Long electionId) {
    if (requestedSelections.size() != PublicOffice.values().length) {
      throw new IllegalArgumentException("Exactly one selection for each public office is required");
    }
    Map<PublicOffice, BallotSelectionData> selections = new EnumMap<>(PublicOffice.class);
    List<CandidacyData> candidacies = electionService.findApprovedCandidaciesByElectionId(electionId);
    for (VoteSelectionCommand requested : requestedSelections) {
      if (requested == null || requested.publicOffice() == null || requested.blank() == null) {
        throw new IllegalArgumentException("Every selection requires a public office and blank flag");
      }
      PublicOffice office;
      try {
        office = PublicOffice.valueOf(requested.publicOffice().trim().toUpperCase(Locale.ROOT));
      } catch (IllegalArgumentException exception) {
        throw new IllegalArgumentException("Public office must be PRESIDENCIA or ALCALDIA");
      }
      if (selections.containsKey(office)) {
        throw new IllegalArgumentException("Only one selection per public office is allowed");
      }
      if (requested.blank()) {
        if (requested.candidacyId() != null) {
          throw new IllegalArgumentException("A blank vote cannot include a candidacy");
        }
      } else {
        if (requested.candidacyId() == null) {
          throw new IllegalArgumentException("A candidacy is required for a non-blank vote");
        }
        CandidacyData candidacy = candidacies.stream()
            .filter(candidate -> candidate.id().equals(requested.candidacyId()))
            .findFirst()
            .orElseThrow(() -> new VotacionesConflictException(
                "Selected candidacy is not approved for this election"));
        if (candidacy.publicOffice() != office) {
          throw new VotacionesConflictException("Selected candidacy belongs to another public office");
        }
        if (office == PublicOffice.ALCALDIA
            && !registration.municipalityCode().equals(candidacy.municipalityCode())) {
          throw new VotacionesConflictException("Selected mayoral candidacy is outside the voter's municipality");
        }
      }
      selections.put(office, new BallotSelectionData(office, requested.candidacyId(), requested.blank()));
    }
    if (!selections.containsKey(PublicOffice.PRESIDENCIA)
        || !selections.containsKey(PublicOffice.ALCALDIA)) {
      throw new IllegalArgumentException("A selection for PRESIDENCIA and ALCALDIA is required");
    }
    return selections;
  }
}

package com.sa.elecciones.votaciones.feat.consultballot.application;

import com.sa.elecciones.elections.application.api.IElection;
import com.sa.elecciones.elections.application.model.CandidacyData;
import com.sa.elecciones.elections.domain.PublicOffice;
import com.sa.elecciones.votaciones.application.exception.VotacionesConflictException;
import com.sa.elecciones.votaciones.application.exception.VotacionesNotFoundException;
import com.sa.elecciones.votaciones.application.model.RegisterElectoralData;
import com.sa.elecciones.votaciones.application.port.out.IRegistrationQueryRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ConsultBallotUseCase {
  private final IElection electionService;
  private final IRegistrationQueryRepository registrationRepository;

  public ConsultBallotUseCase(
      IElection electionService, IRegistrationQueryRepository registrationRepository) {
    this.electionService = electionService;
    this.registrationRepository = registrationRepository;
  }

  @Transactional(readOnly = true)
  public ConsultBallotResult execute(ConsultBallotQuery query) {
    if (query == null || query.electionId() == null || query.userId() == null) {
      throw new IllegalArgumentException("Election and authenticated user are required");
    }
    if (electionService.findElectionById(query.electionId()).isEmpty()) {
      throw new VotacionesNotFoundException("Election not found");
    }
    RegisterElectoralData registration = registrationRepository
        .findByElectionIdAndUserId(query.electionId(), query.userId())
        .orElseThrow(() -> new VotacionesConflictException("Voter is not registered for this election"));
    List<CandidacyData> approvedCandidates = electionService
        .findApprovedCandidaciesByElectionId(query.electionId());
    List<CandidacyData> presidential = approvedCandidates.stream()
        .filter(candidate -> candidate.publicOffice() == PublicOffice.PRESIDENCIA)
        .toList();
    List<CandidacyData> mayoral = approvedCandidates.stream()
        .filter(candidate -> candidate.publicOffice() == PublicOffice.ALCALDIA)
        .filter(candidate -> registration.municipalityCode().equals(candidate.municipalityCode()))
        .toList();
    if (presidential.isEmpty() || mayoral.isEmpty()) {
      throw new VotacionesConflictException("The electoral ballot is not available yet");
    }
    return new ConsultBallotResult(
        query.electionId(), registration.municipalityCode(), presidential, mayoral);
  }
}

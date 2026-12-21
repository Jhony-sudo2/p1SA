package com.sa.elecciones.votaciones.feat.consultregistration.application;

import com.sa.elecciones.elections.application.api.IElection;
import com.sa.elecciones.elections.application.model.ElectionData;
import com.sa.elecciones.elections.application.model.ElectoralTableData;
import com.sa.elecciones.elections.application.model.PollingStationData;
import com.sa.elecciones.votaciones.application.exception.VotacionesNotFoundException;
import com.sa.elecciones.votaciones.application.port.out.IRegistrationQueryRepository;
import com.sa.elecciones.votaciones.application.model.RegisterElectoralData;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ConsultRegistrationUseCase {
  private final IRegistrationQueryRepository registrationRepository;
  private final IElection electionService;

  public ConsultRegistrationUseCase(
      IRegistrationQueryRepository registrationRepository, IElection electionService) {
    this.registrationRepository = registrationRepository;
    this.electionService = electionService;
  }

  @Transactional(readOnly = true)
  public ConsultRegistrationResult execute(ConsultRegistrationQuery query) {
    if (query == null || query.electionId() == null || query.userId() == null) {
      throw new IllegalArgumentException("Election and authenticated user are required");
    }
    RegisterElectoralData registration = registrationRepository
        .findByElectionIdAndUserId(query.electionId(), query.userId())
        .orElseThrow(() -> new VotacionesNotFoundException("Electoral registration not found"));
    ElectionData election = electionService.findElectionById(query.electionId())
        .orElseThrow(() -> new VotacionesNotFoundException("Election not found"));
    ElectoralTableData table = electionService.findTableById(registration.electoralTableId())
        .orElseThrow(() -> new VotacionesNotFoundException("Assigned electoral table not found"));
    PollingStationData station = electionService.findStationById(table.pollingStationId())
        .orElseThrow(() -> new VotacionesNotFoundException("Assigned polling station not found"));
    return new ConsultRegistrationResult(registration, election, station, table);
  }
}

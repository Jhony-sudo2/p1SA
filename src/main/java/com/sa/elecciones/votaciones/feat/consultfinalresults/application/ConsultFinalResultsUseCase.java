package com.sa.elecciones.votaciones.feat.consultfinalresults.application;

import com.sa.elecciones.elections.application.api.IElection;
import com.sa.elecciones.elections.application.model.ElectionData;
import com.sa.elecciones.elections.domain.ElectionState;
import com.sa.elecciones.votaciones.application.exception.VotacionesNotFoundException;
import com.sa.elecciones.votaciones.application.model.ElectionResultData;
import com.sa.elecciones.votaciones.application.model.PublishedElectionResultsData;
import com.sa.elecciones.votaciones.application.port.out.IElectionResultsRepository;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ConsultFinalResultsUseCase {
  private final IElection electionService;
  private final IElectionResultsRepository resultsRepository;

  public ConsultFinalResultsUseCase(
      IElection electionService, IElectionResultsRepository resultsRepository) {
    this.electionService = electionService;
    this.resultsRepository = resultsRepository;
  }

  @Transactional(readOnly = true)
  public ConsultFinalResultsResult execute(ConsultFinalResultsQuery query) {
    if (query == null || query.electionId() == null) {
      throw new IllegalArgumentException("Election id is required");
    }
    ElectionData election = electionService.findElectionById(query.electionId())
        .orElseThrow(() -> new VotacionesNotFoundException("Election not found"));
    if (election.state() != ElectionState.PUBLICADA) {
      throw new VotacionesNotFoundException("Final results have not been published");
    }
    String scope = normalizeScope(query.scope());
    String scopeCode = normalizeScopeCode(scope, query.scopeCode());
    List<ElectionResultData> results = resultsRepository.findByElectionAndScope(
        query.electionId(), scope, scopeCode);
    if (results.isEmpty() || results.stream().anyMatch(result -> !"DEFINITIVO".equals(result.publicationState()))) {
      throw new VotacionesNotFoundException("Final results have not been published for this scope");
    }
    return new ConsultFinalResultsResult(new PublishedElectionResultsData(
        election.id(), election.code(), election.name(), scope, scopeCode, "DEFINITIVO", results));
  }

  private String normalizeScope(String scope) {
    if (scope == null || scope.isBlank()) {
      throw new IllegalArgumentException("Scope is required");
    }
    String normalized = scope.trim().toUpperCase(Locale.ROOT);
    if (!List.of("NACIONAL", "DEPARTAMENTAL", "MUNICIPAL").contains(normalized)) {
      throw new IllegalArgumentException("Scope must be NACIONAL, DEPARTAMENTAL or MUNICIPAL");
    }
    return normalized;
  }

  private String normalizeScopeCode(String scope, String scopeCode) {
    if ("NACIONAL".equals(scope)) {
      return "NACIONAL";
    }
    if (scopeCode == null || scopeCode.isBlank()) {
      throw new IllegalArgumentException("Scope code is required for departmental and municipal results");
    }
    return scopeCode.trim();
  }
}

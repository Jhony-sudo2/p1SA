package com.sa.elecciones.votaciones.feat.closetally.application;

import com.sa.elecciones.elections.application.api.IElection;
import com.sa.elecciones.elections.application.model.CandidacyData;
import com.sa.elecciones.elections.application.model.ElectionData;
import com.sa.elecciones.elections.application.model.PollingStationData;
import com.sa.elecciones.elections.domain.ElectionState;
import com.sa.elecciones.elections.domain.PublicOffice;
import com.sa.elecciones.votaciones.application.exception.VotacionesConflictException;
import com.sa.elecciones.votaciones.application.exception.VotacionesNotFoundException;
import com.sa.elecciones.votaciones.application.model.BallotSelectionCountData;
import com.sa.elecciones.votaciones.application.model.ElectionResultData;
import com.sa.elecciones.votaciones.application.model.ElectionResultDetailData;
import com.sa.elecciones.votaciones.application.port.out.IElectionResultsRepository;
import com.sa.elecciones.votaciones.feat.closetally.application.port.out.ICloseAndTallyRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CloseAndTallyUseCase {
  private static final String UNPUBLISHED = "SIN_PUBLICAR";
  private static final String NATIONAL_SCOPE = "NACIONAL";
  private static final String DEPARTMENT_SCOPE = "DEPARTAMENTAL";
  private static final String MUNICIPAL_SCOPE = "MUNICIPAL";
  private final IElection electionService;
  private final ICloseAndTallyRepository tallyRepository;
  private final IElectionResultsRepository resultsRepository;

  public CloseAndTallyUseCase(
      IElection electionService,
      ICloseAndTallyRepository tallyRepository,
      IElectionResultsRepository resultsRepository) {
    this.electionService = electionService;
    this.tallyRepository = tallyRepository;
    this.resultsRepository = resultsRepository;
  }

  @Transactional
  public CloseAndTallyResult execute(CloseAndTallyCommand command) {
    if (command == null || command.electionId() == null || command.evaluationDate() == null) {
      throw new IllegalArgumentException("Election id and evaluation date are required");
    }
    ElectionData election = electionService.findElectionByIdForUpdate(command.electionId())
        .orElseThrow(() -> new VotacionesNotFoundException("Election not found"));
    if (election.state() != ElectionState.ABIERTA
        || command.evaluationDate().isBefore(election.endDate())) {
      throw new VotacionesConflictException("Election cannot be tallied before its closing date");
    }
    if (hasResults(command.electionId())) {
      throw new VotacionesConflictException("Results have already been calculated for this election");
    }
    List<PollingStationData> stations = electionService.findStationsByElectionId(command.electionId());
    Map<String, String> departmentsByMunicipality = new TreeMap<>();
    for (PollingStationData station : stations) {
      departmentsByMunicipality.put(station.municipalityCode(), station.departmentCode());
    }
    List<CandidacyData> candidacies = electionService
        .findApprovedCandidaciesByElectionId(command.electionId());
    List<BallotSelectionCountData> selectionCounts = tallyRepository
        .findSelectionCounts(command.electionId());
    for (BallotSelectionCountData selection : selectionCounts) {
      departmentsByMunicipality.putIfAbsent(
          selection.municipalityCode(), departmentOf(selection.municipalityCode(), stations));
    }
    List<ElectionResultData> calculated = new ArrayList<>();
    Set<String> departments = new LinkedHashSet<>(departmentsByMunicipality.values());
    Set<String> municipalities = new LinkedHashSet<>(departmentsByMunicipality.keySet());

    calculated.add(calculate(
        command.electionId(), PublicOffice.PRESIDENCIA, NATIONAL_SCOPE, NATIONAL_SCOPE,
        municipalities, candidacies, selectionCounts, tallyRepository.countAcceptedBallots(command.electionId()),
        command.evaluationDate()));
    for (String departmentCode : departments) {
      Set<String> departmentMunicipalities = municipalities.stream()
          .filter(code -> departmentCode.equals(departmentsByMunicipality.get(code)))
          .collect(java.util.stream.Collectors.toCollection(LinkedHashSet::new));
      calculated.add(calculate(
          command.electionId(), PublicOffice.PRESIDENCIA, DEPARTMENT_SCOPE, departmentCode,
          departmentMunicipalities, candidacies, selectionCounts,
          countBallots(departmentMunicipalities, command.electionId()), command.evaluationDate()));
    }
    for (String municipalityCode : municipalities) {
      Set<String> municipality = Set.of(municipalityCode);
      long totalBallots = tallyRepository.countAcceptedBallotsByMunicipality(
          command.electionId(), municipalityCode);
      calculated.add(calculate(
          command.electionId(), PublicOffice.PRESIDENCIA, MUNICIPAL_SCOPE, municipalityCode,
          municipality, candidacies, selectionCounts, totalBallots, command.evaluationDate()));
      calculated.add(calculate(
          command.electionId(), PublicOffice.ALCALDIA, MUNICIPAL_SCOPE, municipalityCode,
          municipality, candidacies, selectionCounts, totalBallots, command.evaluationDate()));
    }
    resultsRepository.saveCalculatedResults(calculated);
    return new CloseAndTallyResult(command.electionId(), calculated.size(), command.evaluationDate());
  }

  private boolean hasResults(Long electionId) {
    return resultsRepository.countByElectionAndPublicationState(electionId, UNPUBLISHED) > 0
        || resultsRepository.countByElectionAndPublicationState(electionId, "PRELIMINAR") > 0
        || resultsRepository.countByElectionAndPublicationState(electionId, "DEFINITIVO") > 0;
  }

  private long countBallots(Set<String> municipalities, Long electionId) {
    long total = 0;
    for (String municipalityCode : municipalities) {
      total += tallyRepository.countAcceptedBallotsByMunicipality(electionId, municipalityCode);
    }
    return total;
  }

  private ElectionResultData calculate(
      Long electionId,
      PublicOffice office,
      String scope,
      String scopeCode,
      Set<String> municipalities,
      List<CandidacyData> candidacies,
      List<BallotSelectionCountData> selectionCounts,
      long totalBallots,
      java.time.OffsetDateTime calculatedAt) {
    long blankVotes = selectionCounts.stream()
        .filter(count -> count.publicOffice() == office && count.blank())
        .filter(count -> municipalities.contains(count.municipalityCode()))
        .mapToLong(BallotSelectionCountData::votes)
        .sum();
    Map<Long, Long> votesByCandidacy = new HashMap<>();
    for (BallotSelectionCountData count : selectionCounts) {
      if (count.publicOffice() == office && !count.blank()
          && municipalities.contains(count.municipalityCode())) {
        votesByCandidacy.merge(count.candidacyId(), count.votes(), Long::sum);
      }
    }
    List<ElectionResultDetailData> details = candidacies.stream()
        .filter(candidate -> candidate.publicOffice() == office)
        .filter(candidate -> office == PublicOffice.PRESIDENCIA
            || municipalities.contains(candidate.municipalityCode()))
        .map(candidate -> {
          long votes = votesByCandidacy.getOrDefault(candidate.id(), 0L);
          return new ElectionResultDetailData(
              candidate.id(), votes, percentage(votes, totalBallots));
        })
        .toList();
    return new ElectionResultData(
        null, electionId, office, scope, scopeCode, blankVotes, percentage(blankVotes, totalBallots),
        totalBallots, UNPUBLISHED, calculatedAt, null, details);
  }

  private BigDecimal percentage(long votes, long total) {
    if (total == 0) {
      return BigDecimal.ZERO.setScale(2);
    }
    return BigDecimal.valueOf(votes).multiply(BigDecimal.valueOf(100))
        .divide(BigDecimal.valueOf(total), 2, RoundingMode.HALF_UP);
  }

  private String departmentOf(String municipalityCode, List<PollingStationData> stations) {
    return stations.stream()
        .filter(station -> station.municipalityCode().equals(municipalityCode))
        .map(PollingStationData::departmentCode)
        .findFirst()
        .orElseThrow(() -> new VotacionesConflictException(
            "No department is configured for ballot municipality " + municipalityCode));
  }
}

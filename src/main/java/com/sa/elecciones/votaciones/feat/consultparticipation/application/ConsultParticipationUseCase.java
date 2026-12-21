package com.sa.elecciones.votaciones.feat.consultparticipation.application;

import com.sa.elecciones.elections.application.api.IElection;
import com.sa.elecciones.elections.application.model.ElectionData;
import com.sa.elecciones.elections.application.model.PollingStationData;
import com.sa.elecciones.elections.domain.ElectionState;
import com.sa.elecciones.votaciones.application.exception.VotacionesConflictException;
import com.sa.elecciones.votaciones.application.exception.VotacionesNotFoundException;
import com.sa.elecciones.votaciones.application.model.ParticipationCountData;
import com.sa.elecciones.votaciones.feat.consultparticipation.application.port.out.IConsultParticipationRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ConsultParticipationUseCase {
  private static final String NATIONAL_SCOPE = "NACIONAL";
  private static final String DEPARTMENT_SCOPE = "DEPARTAMENTAL";
  private static final String MUNICIPAL_SCOPE = "MUNICIPAL";
  private final IElection electionService;
  private final IConsultParticipationRepository repository;

  public ConsultParticipationUseCase(
      IElection electionService, IConsultParticipationRepository repository) {
    this.electionService = electionService;
    this.repository = repository;
  }

  @Transactional(readOnly = true)
  public ConsultParticipationResult execute(ConsultParticipationQuery query) {
    if (query == null || query.electionId() == null) {
      throw new IllegalArgumentException("Election id is required");
    }
    ElectionData election = electionService.findElectionById(query.electionId())
        .orElseThrow(() -> new VotacionesNotFoundException("Election not found"));
    if (election.state() != ElectionState.ABIERTA
        && election.state() != ElectionState.CERRADA
        && election.state() != ElectionState.PUBLICADA) {
      throw new VotacionesConflictException("Participation is available only after voting opens");
    }
    List<PollingStationData> stations = electionService.findStationsByElectionId(query.electionId());
    List<ParticipationCountData> counts = repository.findParticipationCounts(query.electionId());
    Map<String, ParticipationCountData> byMunicipality = new LinkedHashMap<>();
    for (ParticipationCountData count : counts) {
      ParticipationCountData previous = byMunicipality.get(count.municipalityCode());
      if (previous == null) {
        byMunicipality.put(count.municipalityCode(), count);
      } else {
        byMunicipality.put(count.municipalityCode(), new ParticipationCountData(
            previous.departmentCode(), count.municipalityCode(),
            previous.registeredVoters() + count.registeredVoters(),
            previous.participants() + count.participants()));
      }
    }
    Map<String, String> municipalityDepartments = new TreeMap<>();
    for (PollingStationData station : stations) {
      municipalityDepartments.put(station.municipalityCode(), station.departmentCode());
    }
    for (ParticipationCountData count : counts) {
      municipalityDepartments.putIfAbsent(count.municipalityCode(), count.departmentCode());
    }

    String municipalityCode = normalize(query.municipalityCode());
    String departmentCode = normalize(query.departmentCode());
    if (municipalityCode != null) {
      String municipalityDepartment = municipalityDepartments.get(municipalityCode);
      if (municipalityDepartment == null) {
        throw new VotacionesNotFoundException("Municipality is not part of this election");
      }
      if (departmentCode != null && !departmentCode.equals(municipalityDepartment)) {
        throw new IllegalArgumentException("Municipality does not belong to the requested department");
      }
      return new ConsultParticipationResult(query.electionId(), List.of(metric(
          MUNICIPAL_SCOPE, municipalityCode, byMunicipality.get(municipalityCode))));
    }
    if (departmentCode != null) {
      List<String> departmentMunicipalities = municipalityDepartments.entrySet().stream()
          .filter(entry -> departmentCode.equals(entry.getValue()))
          .map(Map.Entry::getKey)
          .toList();
      if (departmentMunicipalities.isEmpty()) {
        throw new VotacionesNotFoundException("Department is not part of this election");
      }
      long registered = 0;
      long participants = 0;
      List<ParticipationMetricData> metrics = new ArrayList<>();
      for (String code : departmentMunicipalities) {
        ParticipationCountData data = byMunicipality.get(code);
        metrics.add(metric(MUNICIPAL_SCOPE, code, data));
        registered += registered(data);
        participants += participants(data);
      }
      metrics.add(0, metric(DEPARTMENT_SCOPE, departmentCode, registered, participants));
      return new ConsultParticipationResult(query.electionId(), metrics);
    }

    Map<String, long[]> departments = new TreeMap<>();
    long nationalRegistered = 0;
    long nationalParticipants = 0;
    List<ParticipationMetricData> municipalMetrics = new ArrayList<>();
    for (Map.Entry<String, String> entry : municipalityDepartments.entrySet()) {
      ParticipationCountData data = byMunicipality.get(entry.getKey());
      long registered = registered(data);
      long participants = participants(data);
      long[] departmentTotals = departments.computeIfAbsent(entry.getValue(), ignored -> new long[2]);
      departmentTotals[0] += registered;
      departmentTotals[1] += participants;
      nationalRegistered += registered;
      nationalParticipants += participants;
      municipalMetrics.add(metric(MUNICIPAL_SCOPE, entry.getKey(), registered, participants));
    }
    List<ParticipationMetricData> metrics = new ArrayList<>();
    metrics.add(metric(NATIONAL_SCOPE, NATIONAL_SCOPE, nationalRegistered, nationalParticipants));
    departments.forEach((code, totals) ->
        metrics.add(metric(DEPARTMENT_SCOPE, code, totals[0], totals[1])));
    metrics.addAll(municipalMetrics);
    return new ConsultParticipationResult(query.electionId(), metrics);
  }

  private ParticipationMetricData metric(
      String scope, String scopeCode, ParticipationCountData data) {
    return metric(scope, scopeCode, registered(data), participants(data));
  }

  private ParticipationMetricData metric(
      String scope, String scopeCode, long registered, long participants) {
    BigDecimal participationPercentage = registered == 0
        ? BigDecimal.ZERO.setScale(2)
        : BigDecimal.valueOf(participants).multiply(BigDecimal.valueOf(100))
            .divide(BigDecimal.valueOf(registered), 2, RoundingMode.HALF_UP);
    BigDecimal abstentionPercentage = BigDecimal.valueOf(100)
        .subtract(participationPercentage).setScale(2, RoundingMode.HALF_UP);
    return new ParticipationMetricData(
        scope, scopeCode, registered, participants, participationPercentage, abstentionPercentage);
  }

  private long registered(ParticipationCountData data) {
    return data == null ? 0 : data.registeredVoters();
  }

  private long participants(ParticipationCountData data) {
    return data == null ? 0 : data.participants();
  }

  private String normalize(String value) {
    return value == null || value.isBlank() ? null : value.trim();
  }
}

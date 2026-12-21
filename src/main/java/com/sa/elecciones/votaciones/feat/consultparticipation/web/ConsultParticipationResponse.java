package com.sa.elecciones.votaciones.feat.consultparticipation.web;

import java.math.BigDecimal;
import java.util.List;

public record ConsultParticipationResponse(Long electionId, List<MetricResponse> metrics) {
  public record MetricResponse(
      String scope,
      String scopeCode,
      long registeredVoters,
      long participants,
      BigDecimal participationPercentage,
      BigDecimal abstentionPercentage) {}
}

package com.sa.elecciones.votaciones.feat.consultparticipation.web;

import com.sa.elecciones.votaciones.feat.consultparticipation.application.ConsultParticipationQuery;
import com.sa.elecciones.votaciones.feat.consultparticipation.application.ConsultParticipationResult;

public final class Mapper {
  private Mapper() {}

  public static ConsultParticipationQuery toQuery(ConsultParticipationRequest request) {
    return new ConsultParticipationQuery(
        request.electionId(), request.departmentCode(), request.municipalityCode());
  }

  public static ConsultParticipationResponse toResponse(ConsultParticipationResult result) {
    return new ConsultParticipationResponse(result.electionId(), result.metrics().stream()
        .map(metric -> new ConsultParticipationResponse.MetricResponse(
            metric.scope(), metric.scopeCode(), metric.registeredVoters(), metric.participants(),
            metric.participationPercentage(), metric.abstentionPercentage()))
        .toList());
  }
}

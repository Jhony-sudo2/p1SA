package com.sa.elecciones.votaciones.feat.consultparticipation.application;

import java.util.List;

public record ConsultParticipationResult(Long electionId, List<ParticipationMetricData> metrics) {
  public ConsultParticipationResult {
    metrics = List.copyOf(metrics);
  }
}

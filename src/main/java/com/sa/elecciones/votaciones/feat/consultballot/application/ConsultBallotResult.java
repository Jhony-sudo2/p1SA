package com.sa.elecciones.votaciones.feat.consultballot.application;

import com.sa.elecciones.elections.application.model.CandidacyData;
import java.util.List;

public record ConsultBallotResult(
    Long electionId,
    String municipalityCode,
    List<CandidacyData> presidentialCandidates,
    List<CandidacyData> mayoralCandidates) {
  public ConsultBallotResult {
    presidentialCandidates = List.copyOf(presidentialCandidates);
    mayoralCandidates = List.copyOf(mayoralCandidates);
  }
}

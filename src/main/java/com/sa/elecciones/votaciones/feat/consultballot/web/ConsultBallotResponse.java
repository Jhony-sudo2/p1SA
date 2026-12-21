package com.sa.elecciones.votaciones.feat.consultballot.web;

import java.util.List;

public record ConsultBallotResponse(
    Long electionId,
    String municipalityCode,
    List<CandidateOption> presidentialCandidates,
    List<CandidateOption> mayoralCandidates) {
  public record CandidateOption(
      Long candidacyId,
      String publicOffice,
      String cui,
      String municipalityCode,
      String partyCode,
      String photoFileId) {}
}

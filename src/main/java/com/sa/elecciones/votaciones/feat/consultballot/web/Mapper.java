package com.sa.elecciones.votaciones.feat.consultballot.web;

import com.sa.elecciones.elections.application.model.CandidacyData;
import com.sa.elecciones.votaciones.feat.consultballot.application.ConsultBallotQuery;
import com.sa.elecciones.votaciones.feat.consultballot.application.ConsultBallotResult;
import java.util.List;

public final class Mapper {
  private Mapper() {}

  public static ConsultBallotQuery toQuery(ConsultBallotRequest request) {
    return new ConsultBallotQuery(request.electionId(), request.userId());
  }

  public static ConsultBallotResponse toResponse(ConsultBallotResult result) {
    return new ConsultBallotResponse(
        result.electionId(), result.municipalityCode(),
        result.presidentialCandidates().stream().map(Mapper::toOption).toList(),
        result.mayoralCandidates().stream().map(Mapper::toOption).toList());
  }

  private static ConsultBallotResponse.CandidateOption toOption(CandidacyData data) {
    return new ConsultBallotResponse.CandidateOption(
        data.id(), data.publicOffice().name(), data.candidateCui(), data.municipalityCode(),
        data.partyCode(), data.photoFileId());
  }
}

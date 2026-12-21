package com.sa.elecciones.votaciones.feat.closetally.application.port.out;

import com.sa.elecciones.votaciones.application.model.BallotSelectionCountData;
import java.util.List;

public interface ICloseAndTallyRepository {
  List<BallotSelectionCountData> findSelectionCounts(Long electionId);

  long countAcceptedBallots(Long electionId);

  long countAcceptedBallotsByMunicipality(Long electionId, String municipalityCode);
}

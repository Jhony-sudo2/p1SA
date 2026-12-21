package com.sa.elecciones.votaciones.feat.castvote.application.port.out;

import com.sa.elecciones.votaciones.application.model.BallotSelectionData;
import com.sa.elecciones.votaciones.application.model.VoterParticipationData;
import java.util.List;

public interface ICastVoteRepository {
  boolean hasVoterParticipated(Long electionId, Long userId);

  void saveParticipationAndAnonymousBallot(
      VoterParticipationData participation, String municipalityCode,
      List<BallotSelectionData> selections);
}

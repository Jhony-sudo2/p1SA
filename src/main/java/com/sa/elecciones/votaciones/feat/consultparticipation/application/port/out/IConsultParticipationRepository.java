package com.sa.elecciones.votaciones.feat.consultparticipation.application.port.out;

import com.sa.elecciones.votaciones.application.model.ParticipationCountData;
import java.util.List;

public interface IConsultParticipationRepository {
  List<ParticipationCountData> findParticipationCounts(Long electionId);
}

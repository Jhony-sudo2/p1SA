package com.sa.elecciones.votaciones.feat.consultelectoralroll.application.port.out;

import com.sa.elecciones.votaciones.application.model.RegisterElectoralData;
import java.util.List;

public interface IConsultElectoralRollRepository {
  List<RegisterElectoralData> findRegistrationsByElectionId(Long electionId);
}

package com.sa.elecciones.votaciones.application.port.out;

import com.sa.elecciones.votaciones.application.model.RegisterElectoralData;
import java.util.Optional;

public interface IRegistrationQueryRepository {
  Optional<RegisterElectoralData> findByElectionIdAndUserId(Long electionId, Long userId);
}

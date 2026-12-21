package com.sa.elecciones.votaciones.feat.registerelectoral.application.port.out;

import com.sa.elecciones.votaciones.application.model.RegisterElectoralData;

public interface IRegisterElectoralRepository {
    boolean existsByElectionIdAndUserId(Long electionId, Long userId);

    RegisterElectoralData save(RegisterElectoralData registerElectoralData);
}

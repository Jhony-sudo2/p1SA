package com.sa.elecciones.elections.application.port.out;

import com.sa.elecciones.elections.application.model.ElectionData;
import java.util.Optional;

public interface IElectionRepository {
  Optional<ElectionData> findElectionByCode(String code);
  Optional<ElectionData> findElectionById(Long id);
  ElectionData saveElection(ElectionData election);
}

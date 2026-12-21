package com.sa.elecciones.elections.application.port.out;

import com.sa.elecciones.elections.application.model.ElectionData;
import java.util.List;
import java.util.Optional;

public interface IElectionRepository {
  Optional<ElectionData> findElectionByCode(String code);
  Optional<ElectionData> findElectionByCodeForUpdate(String code);

  Optional<ElectionData> findElectionById(Long id);

  boolean existsElectionByCode(String code);

  boolean existsUnpublishedElection();

  ElectionData saveElection(ElectionData election);

  List<ElectionData> findAllElections();
}

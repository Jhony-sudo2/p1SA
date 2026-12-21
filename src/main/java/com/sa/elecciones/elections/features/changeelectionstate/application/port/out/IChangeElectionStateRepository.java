package com.sa.elecciones.elections.features.changeelectionstate.application.port.out;

import com.sa.elecciones.elections.application.model.ElectionChangeData;
import com.sa.elecciones.elections.application.model.ElectionData;
import com.sa.elecciones.elections.application.model.PollingStationData;
import com.sa.elecciones.elections.domain.PublicOffice;
import java.util.List;
import java.util.Optional;

public interface IChangeElectionStateRepository {
  Optional<ElectionData> findElectionByCodeForUpdate(String code);

  ElectionChangeData saveElectionChange(ElectionChangeData change);

  boolean hasApprovedOffice(Long electionId, PublicOffice office, String municipalityCode);

  boolean hasApprovedPresidency(Long electionId);

  List<PollingStationData> findStationsByElectionId(Long electionId);

  boolean hasAnyStation(Long electionId);

  boolean everyStationHasTable(Long electionId);
}

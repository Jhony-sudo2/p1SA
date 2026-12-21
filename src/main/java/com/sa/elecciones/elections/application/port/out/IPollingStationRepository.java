package com.sa.elecciones.elections.application.port.out;

import com.sa.elecciones.elections.application.model.PollingStationData;
import java.util.Optional;

public interface IPollingStationRepository {
  Optional<PollingStationData> findStationById(Long id);

  boolean hasStationForMunicipality(Long electionId, String municipalityCode);
}

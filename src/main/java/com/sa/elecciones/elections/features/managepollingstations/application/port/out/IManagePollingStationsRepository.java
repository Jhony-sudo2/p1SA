package com.sa.elecciones.elections.features.managepollingstations.application.port.out;

import com.sa.elecciones.elections.application.model.PollingStationData;
import com.sa.elecciones.elections.domain.PublicOffice;
import java.util.List;

public interface IManagePollingStationsRepository {
  List<PollingStationData> findStationsByElectionCode(String electionCode);

  boolean existsByElectionAndCode(Long electionId, String code, Long excludingId);

  boolean hasOtherStationForMunicipality(
      Long electionId, String municipalityCode, Long excludingId);

  PollingStationData saveStation(PollingStationData station);

  void deleteStationById(Long id);

  boolean hasTables(Long stationId);

  boolean hasActiveOffice(Long electionId, PublicOffice office, String municipalityCode);
}

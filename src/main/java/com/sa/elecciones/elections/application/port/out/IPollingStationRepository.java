package com.sa.elecciones.elections.application.port.out;

import com.sa.elecciones.elections.application.model.PollingStationData;
import java.util.List;
import java.util.Optional;

public interface IPollingStationRepository {
  Optional<PollingStationData> findStationById(Long id);

  List<PollingStationData> findStationsByElectionCode(String electionCode);

  List<PollingStationData> findStationsByElectionId(Long electionId);

  boolean existsByElectionAndCode(Long electionId, String code, Long excludingId);

  boolean hasStationForMunicipality(Long electionId, String municipalityCode);

  boolean hasOtherStationForMunicipality(Long electionId, String municipalityCode, Long excludingId);

  boolean hasAnyStation(Long electionId);

  boolean everyStationHasTable(Long electionId);

  PollingStationData saveStation(PollingStationData station);

  void deleteStationById(Long id);
}

package com.sa.elecciones.elections.features.managetables.application.port.out;

import com.sa.elecciones.elections.application.model.ElectoralTableData;
import java.util.List;
import java.util.Optional;

public interface IManageElectoralTablesRepository {
  Optional<ElectoralTableData> findTableById(Long id);

  List<ElectoralTableData> findTablesByStationId(Long stationId);

  boolean existsByStationAndCode(Long stationId, String code, Long excludingId);

  ElectoralTableData saveTable(ElectoralTableData table);

  void deleteTableById(Long id);
}

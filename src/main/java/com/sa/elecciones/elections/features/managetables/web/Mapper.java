package com.sa.elecciones.elections.features.managetables.web;

import com.sa.elecciones.elections.application.model.ElectoralTableData;
import com.sa.elecciones.elections.features.managetables.application.ElectoralTableCommand;
import com.sa.elecciones.elections.features.managetables.application.ManageElectoralTablesResult;
import java.util.List;

public final class Mapper {
  private Mapper() {}

  public static ElectoralTableCommand toCommand(ManageElectoralTablesRequest request) {
    return new ElectoralTableCommand(request.code(), request.capacity(), request.evaluationDate());
  }

  public static ManageElectoralTablesResponse toResponse(ManageElectoralTablesResult result) {
    return toResponse(result.table());
  }

  public static List<ManageElectoralTablesResponse> toListResponse(ManageElectoralTablesResult result) {
    return result.tables().stream().map(Mapper::toResponse).toList();
  }

  private static ManageElectoralTablesResponse toResponse(ElectoralTableData data) {
    return new ManageElectoralTablesResponse(data.id(), data.pollingStationId(), data.stationCode(),
        data.code(), data.capacity(), data.createdAt(), data.updatedAt());
  }
}

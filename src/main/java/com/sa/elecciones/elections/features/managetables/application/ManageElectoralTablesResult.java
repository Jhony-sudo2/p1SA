package com.sa.elecciones.elections.features.managetables.application;

import com.sa.elecciones.elections.application.model.ElectoralTableData;
import java.util.List;

public record ManageElectoralTablesResult(List<ElectoralTableData> tables, ElectoralTableData table) {
  public static ManageElectoralTablesResult forList(List<ElectoralTableData> tables) {
    return new ManageElectoralTablesResult(tables, null);
  }

  public static ManageElectoralTablesResult forTable(ElectoralTableData table) {
    return new ManageElectoralTablesResult(List.of(), table);
  }
}

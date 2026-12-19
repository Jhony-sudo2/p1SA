package com.sa.elecciones.territories.application.port.out;

import com.sa.elecciones.territories.application.api.Department;
import com.sa.elecciones.territories.application.api.Municipality;
import java.util.List;

public interface ITerritoryCatalogWriter {
  void upsertCatalog(List<Department> departments, List<Municipality> municipalities);
}
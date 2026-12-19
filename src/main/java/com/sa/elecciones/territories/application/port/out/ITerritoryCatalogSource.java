package com.sa.elecciones.territories.application.port.out;

import com.sa.elecciones.territories.application.api.Department;
import com.sa.elecciones.territories.application.api.Municipality;
import java.util.List;

public interface ITerritoryCatalogSource {
  List<Department> findDepartments();

  List<Municipality> findMunicipalities();
}
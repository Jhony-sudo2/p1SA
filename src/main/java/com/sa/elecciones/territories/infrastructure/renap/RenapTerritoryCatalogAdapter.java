package com.sa.elecciones.territories.infrastructure.renap;

import com.sa.elecciones.integrations.renap.api.IRenap;
import com.sa.elecciones.territories.application.api.Department;
import com.sa.elecciones.territories.application.api.Municipality;
import com.sa.elecciones.territories.application.port.out.ITerritoryCatalogSource;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class RenapTerritoryCatalogAdapter implements ITerritoryCatalogSource {
  private final IRenap renap;

  public RenapTerritoryCatalogAdapter(IRenap renap) {
    this.renap = renap;
  }

  @Override
  public List<Department> findDepartments() {
    return renap.findDepartments().stream()
        .map(department -> new Department(department.code(), department.name()))
        .toList();
  }

  @Override
  public List<Municipality> findMunicipalities() {
    return renap.findMunicipalities().stream()
        .map(
            municipality ->
                new Municipality(
                    municipality.code(), municipality.name(), municipality.departmentCode()))
        .toList();
  }
}
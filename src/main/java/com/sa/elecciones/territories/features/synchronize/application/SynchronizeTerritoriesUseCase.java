package com.sa.elecciones.territories.features.synchronize.application;

import com.sa.elecciones.territories.application.api.Department;
import com.sa.elecciones.territories.application.api.Municipality;
import com.sa.elecciones.territories.application.port.out.ITerritoryCatalogSource;
import com.sa.elecciones.territories.application.port.out.ITerritoryCatalogWriter;
import java.time.Clock;
import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;

@Service
public class SynchronizeTerritoriesUseCase {
  private final ITerritoryCatalogSource catalogSource;
  private final ITerritoryCatalogWriter catalogWriter;
  private final Clock clock;

  public SynchronizeTerritoriesUseCase(
      ITerritoryCatalogSource catalogSource,
      ITerritoryCatalogWriter catalogWriter,
      Clock clock) {
    this.catalogSource = catalogSource;
    this.catalogWriter = catalogWriter;
    this.clock = clock;
  }

  public TerritorySyncResult execute() {
    List<Department> departments = catalogSource.findDepartments();
    List<Municipality> municipalities = catalogSource.findMunicipalities();
    validateCatalog(departments, municipalities);

    Instant synchronizedAt = clock.instant();
    catalogWriter.upsertCatalog(departments, municipalities);

    return new TerritorySyncResult(
        departments.size(), municipalities.size(), synchronizedAt);
  }

  private void validateCatalog(
      List<Department> departments, List<Municipality> municipalities) {
    if (departments == null || departments.isEmpty()) {
      throw new IllegalStateException("RENAP returned no departments");
    }
    if (municipalities == null || municipalities.isEmpty()) {
      throw new IllegalStateException("RENAP returned no municipalities");
    }

    Set<String> departmentCodes = new HashSet<>();
    for (Department department : departments) {
      if (department == null
          || isBlank(department.code())
          || isBlank(department.name())
          || !departmentCodes.add(department.code())) {
        throw new IllegalStateException("RENAP returned an invalid or duplicate department");
      }
    }

    Set<String> municipalityCodes = new HashSet<>();
    for (Municipality municipality : municipalities) {
      if (municipality == null
          || isBlank(municipality.code())
          || isBlank(municipality.name())
          || isBlank(municipality.departmentId())
          || !municipalityCodes.add(municipality.code())) {
        throw new IllegalStateException("RENAP returned an invalid or duplicate municipality");
      }
      if (!departmentCodes.contains(municipality.departmentId())) {
        throw new IllegalStateException(
            "Municipality " + municipality.code() + " references an unknown department");
      }
    }
  }

  private boolean isBlank(String value) {
    return value == null || value.isBlank();
  }
}
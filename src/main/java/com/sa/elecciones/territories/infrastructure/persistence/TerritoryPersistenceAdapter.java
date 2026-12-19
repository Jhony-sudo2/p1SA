package com.sa.elecciones.territories.infrastructure.persistence;

import com.sa.elecciones.territories.application.api.Department;
import com.sa.elecciones.territories.application.api.ITerritoryService;
import com.sa.elecciones.territories.application.api.Municipality;
import com.sa.elecciones.territories.application.exception.TerritoryNotFoundException;
import com.sa.elecciones.territories.application.port.out.ITerritoryCatalogWriter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public class TerritoryPersistenceAdapter implements ITerritoryService, ITerritoryCatalogWriter {
  private final DepartmentRepository departmentRepository;
  private final MunicipalityRepository municipalityRepository;

  public TerritoryPersistenceAdapter(
      DepartmentRepository departmentRepository,
      MunicipalityRepository municipalityRepository) {
    this.departmentRepository = departmentRepository;
    this.municipalityRepository = municipalityRepository;
  }

  @Override
  public Department getDepartmentById(String id) {
    DepartmentEntity department = departmentRepository.findById(id)
        .orElseThrow(() -> new TerritoryNotFoundException("Department not found: " + id));
    return toApiDepartment(department);
  }

  @Override
  public List<Department> getAllDepartments() {
    return departmentRepository.findAll().stream().map(this::toApiDepartment).toList();
  }

  @Override
  public Municipality getMunicipalityById(String id) {
    MunicipalityEntity municipality = municipalityRepository.findById(id)
        .orElseThrow(() -> new TerritoryNotFoundException("Municipality not found: " + id));
    return toApiMunicipality(municipality);
  }

  @Override
  public List<Municipality> getAllMunicipalitiesByDepartmentId(String departmentId) {
    if (!departmentRepository.existsById(departmentId)) {
      throw new TerritoryNotFoundException("Department not found: " + departmentId);
    }
    return municipalityRepository.findAllByDepartment_Code(departmentId).stream()
        .map(this::toApiMunicipality)
        .toList();
  }

  @Override
  @Transactional
  public void upsertCatalog(List<Department> departments, List<Municipality> municipalities) {
    Map<String, DepartmentEntity> existingDepartments = departmentRepository.findAll().stream()
        .collect(Collectors.toMap(DepartmentEntity::getCode, Function.identity()));
    List<DepartmentEntity> departmentsToSave = new ArrayList<>();

    for (Department department : departments) {
      DepartmentEntity entity = existingDepartments.get(department.code());
      if (entity == null) {
        entity = new DepartmentEntity();
        entity.setCode(department.code());
      }
      entity.setName(department.name());
      departmentsToSave.add(entity);
    }

    List<DepartmentEntity> savedDepartments = departmentRepository.saveAll(departmentsToSave);
    Map<String, DepartmentEntity> savedDepartmentsByCode = new HashMap<>();
    for (DepartmentEntity department : savedDepartments) {
      savedDepartmentsByCode.put(department.getCode(), department);
    }

    Map<String, MunicipalityEntity> existingMunicipalities = municipalityRepository.findAll()
        .stream()
        .collect(Collectors.toMap(MunicipalityEntity::getCode, Function.identity()));
    List<MunicipalityEntity> municipalitiesToSave = new ArrayList<>();

    for (Municipality municipality : municipalities) {
      MunicipalityEntity entity = existingMunicipalities.get(municipality.code());
      if (entity == null) {
        entity = new MunicipalityEntity();
        entity.setCode(municipality.code());
      }
      entity.setName(municipality.name());
      entity.setDepartment(savedDepartmentsByCode.get(municipality.departmentId()));
      municipalitiesToSave.add(entity);
    }

    municipalityRepository.saveAll(municipalitiesToSave);
  }

  private Department toApiDepartment(DepartmentEntity entity) {
    return new Department(entity.getCode(), entity.getName());
  }

  private Municipality toApiMunicipality(MunicipalityEntity entity) {
    return new Municipality(
        entity.getCode(), entity.getName(), entity.getDepartment().getCode());
  }
}
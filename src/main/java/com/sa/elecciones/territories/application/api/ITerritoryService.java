package com.sa.elecciones.territories.application.api;

import java.util.List;

public interface ITerritoryService {
    Department getDepartmentById(String id);
    List<Department> getAllDepartments();
    Municipality getMunicipalityById(String id);
    List<Municipality> getAllMunicipalitiesByDepartmentId(String departmentId);

}

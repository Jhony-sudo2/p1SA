package com.sa.elecciones.integrations.renap.api;

import java.util.List;
import java.util.Optional;

public interface RenapPort {
    Optional<Citizen> findCitizenByCui(String cui);

    List<Department> findDepartments();

    Optional<Department> findDepartmentByCode(String code);

    List<Municipality> findMunicipalities();

    Optional<Municipality> findMunicipalityByCode(String code);
}

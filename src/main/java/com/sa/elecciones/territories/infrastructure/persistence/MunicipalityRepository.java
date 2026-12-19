package com.sa.elecciones.territories.infrastructure.persistence;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MunicipalityRepository extends JpaRepository<MunicipalityEntity, String> {
  List<MunicipalityEntity> findAllByDepartment_Code(String departmentCode);
}
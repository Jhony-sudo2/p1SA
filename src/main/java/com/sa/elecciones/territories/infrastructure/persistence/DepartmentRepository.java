package com.sa.elecciones.territories.infrastructure.persistence;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DepartmentRepository extends JpaRepository<DepartmentEntity,String>{
    Optional<DepartmentEntity> findByCode(String code);
}

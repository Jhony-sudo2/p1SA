package com.sa.elecciones.elections.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ElectionChangeRepository extends JpaRepository<ElectionChangeEntity, Long> {}

package com.sa.elecciones.elections.infrastructure.persistence;

import com.sa.elecciones.elections.domain.ElectionState;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ElectionRepository extends JpaRepository<ElectionEntity, Long> {
  Optional<ElectionEntity> findByCode(String code);

  boolean existsByCodeIgnoreCase(String code);

  boolean existsByStateNot(ElectionState state);
}

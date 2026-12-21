package com.sa.elecciones.elections.infrastructure.persistence;

import com.sa.elecciones.elections.domain.ElectionState;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ElectionRepository extends JpaRepository<ElectionEntity, Long> {
  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("select election from ElectionEntity election where election.code = :code")
  Optional<ElectionEntity> findByCodeForUpdate(@Param("code") String code);

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("select election from ElectionEntity election where election.id = :id")
  Optional<ElectionEntity> findByIdForUpdate(@Param("id") Long id);
  Optional<ElectionEntity> findByCode(String code);

  boolean existsByCodeIgnoreCase(String code);

  boolean existsByStateNot(ElectionState state);
}

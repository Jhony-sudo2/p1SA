package com.sa.elecciones.votaciones.infrastructure.persistence;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ElectionResultDetailJpaRepository
    extends JpaRepository<ElectionResultDetailJpaEntity, Long> {
  List<ElectionResultDetailJpaEntity> findByElectionResult_Id(Long electionResultId);

  List<ElectionResultDetailJpaEntity> findByElectionResult_ElectionId(Long electionId);
}

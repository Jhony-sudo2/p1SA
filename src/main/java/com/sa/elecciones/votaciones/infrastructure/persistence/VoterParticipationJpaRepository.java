package com.sa.elecciones.votaciones.infrastructure.persistence;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VoterParticipationJpaRepository
    extends JpaRepository<VoterParticipationJpaEntity, Long> {
  Optional<VoterParticipationJpaEntity> findByElectionIdAndUserId(Long electionId, Long userId);

  List<VoterParticipationJpaEntity> findByElectionIdAndElectoralTableId(
      Long electionId, Long electoralTableId);

  boolean existsByElectionIdAndUserId(Long electionId, Long userId);

  long countByElectionId(Long electionId);

  long countByElectionIdAndElectoralTableId(Long electionId, Long electoralTableId);
}

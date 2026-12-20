package com.sa.elecciones.votaciones.infrastructure.persistence;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ElectoralRegistrationJpaRepository
    extends JpaRepository<ElectoralRegistrationJpaEntity, Long> {
  Optional<ElectoralRegistrationJpaEntity> findByElectionIdAndUserId(Long electionId, Long userId);

  List<ElectoralRegistrationJpaEntity> findByElectionId(Long electionId);

  List<ElectoralRegistrationJpaEntity> findByElectionIdAndElectoralTableId(
      Long electionId, Long electoralTableId);

  List<ElectoralRegistrationJpaEntity> findByElectionIdAndMunicipalityCode(
      Long electionId, String municipalityCode);

  boolean existsByElectionIdAndUserId(Long electionId, Long userId);

  long countByElectionId(Long electionId);

  long countByElectionIdAndElectoralTableId(Long electionId, Long electoralTableId);
}

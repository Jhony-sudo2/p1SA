package com.sa.elecciones.votaciones.infrastructure.persistence;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BallotJpaRepository extends JpaRepository<BallotJpaEntity, Long> {
  Optional<BallotJpaEntity> findByBallotToken(String ballotToken);

  List<BallotJpaEntity> findByElectionId(Long electionId);

  List<BallotJpaEntity> findByElectionIdAndMunicipalityCode(
      Long electionId, String municipalityCode);

  long countByElectionId(Long electionId);

  long countByElectionIdAndMunicipalityCode(Long electionId, String municipalityCode);
}

package com.sa.elecciones.votaciones.infrastructure.persistence;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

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

  @Query(
      value = "select r.department_code as departmentCode, "
          + "r.municipality_code as municipalityCode, count(r.id) as registeredVoters, "
          + "count(p.id) as participants "
          + "from votaciones.electoral_registration r left join votaciones.voter_participation p "
          + "on p.election_id = r.election_id and p.user_id = r.user_id "
          + "where r.election_id = :electionId "
          + "group by r.department_code, r.municipality_code",
      nativeQuery = true)
  List<RegisteredParticipationProjection> findParticipationCounts(
      @Param("electionId") Long electionId);
}

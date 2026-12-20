package com.sa.elecciones.elections.infrastructure.persistence;

import com.sa.elecciones.elections.domain.PoliticalState;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PoliticalPartyRepository extends JpaRepository<PoliticalPartyEntity, Long> {
  List<PoliticalPartyEntity> findByCreatedByUserIdOrderByCreatedAtDesc(Long userId);

  List<PoliticalPartyEntity> findByElection_CodeOrderByCreatedAtDesc(String electionCode);

  List<PoliticalPartyEntity> findAllByOrderByCreatedAtDesc();

  @Query("select count(p) > 0 from PoliticalPartyEntity p where p.election.code = :electionCode "
      + "and lower(trim(p.name)) = lower(trim(:name)) and p.state <> :rejected "
      + "and (:excludingId is null or p.id <> :excludingId)")
  boolean existsActiveName(@Param("electionCode") String electionCode, @Param("name") String name,
      @Param("rejected") PoliticalState rejected, @Param("excludingId") Long excludingId);

  @Query("select count(p) > 0 from PoliticalPartyEntity p where p.election.code = :electionCode "
      + "and lower(trim(p.acronym)) = lower(trim(:acronym)) and p.state <> :rejected "
      + "and (:excludingId is null or p.id <> :excludingId)")
  boolean existsActiveAcronym(@Param("electionCode") String electionCode,
      @Param("acronym") String acronym, @Param("rejected") PoliticalState rejected,
      @Param("excludingId") Long excludingId);

  @Query("select count(p) > 0 from PoliticalPartyEntity p where p.election.code = :electionCode "
      + "and p.createdByUserId = :userId and p.state <> :rejected "
      + "and (:excludingId is null or p.id <> :excludingId)")
  boolean existsActiveRepresentative(@Param("electionCode") String electionCode,
      @Param("userId") Long userId, @Param("rejected") PoliticalState rejected,
      @Param("excludingId") Long excludingId);

  boolean existsByElection_IdAndId(Long electionId, Long id);
}

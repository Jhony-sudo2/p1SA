package com.sa.elecciones.elections.infrastructure.persistence;

import com.sa.elecciones.elections.domain.PoliticalState;
import com.sa.elecciones.elections.domain.PublicOffice;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CandidacyRepository extends JpaRepository<CandidacyEntity, Long> {
  List<CandidacyEntity> findByCreatedByUserIdOrderByCreatedAtDesc(Long userId);

  List<CandidacyEntity> findByElection_CodeOrderByCreatedAtDesc(String electionCode);

  List<CandidacyEntity> findByElection_IdAndStateOrderByPublicOfficeAscMunicipalityCodeAscIdAsc(
      Long electionId, PoliticalState state);

  List<CandidacyEntity> findAllByOrderByCreatedAtDesc();

  @Query("select count(c) > 0 from CandidacyEntity c where c.election.id = :electionId "
      + "and lower(c.candidateCui) = lower(:cui) and c.state <> :rejected "
      + "and (:excludingId is null or c.id <> :excludingId)")
  boolean existsActiveCandidate(@Param("electionId") Long electionId, @Param("cui") String cui,
      @Param("rejected") PoliticalState rejected, @Param("excludingId") Long excludingId);

  @Query("select count(c) > 0 from CandidacyEntity c where c.election.id = :electionId "
      + "and c.politicalParty.id = :partyId and c.publicOffice = :office "
      + "and (:municipalityCode is null or c.municipalityCode = :municipalityCode) "
      + "and c.state <> :rejected and (:excludingId is null or c.id <> :excludingId)")
  boolean existsActiveOffice(@Param("electionId") Long electionId, @Param("partyId") Long partyId,
      @Param("office") PublicOffice office, @Param("municipalityCode") String municipalityCode,
      @Param("rejected") PoliticalState rejected, @Param("excludingId") Long excludingId);

  @Query("select count(c) > 0 from CandidacyEntity c where c.election.id = :electionId "
      + "and c.publicOffice = :office and c.state = :approved "
      + "and (:municipalityCode is null or c.municipalityCode = :municipalityCode)")
  boolean hasApprovedOffice(@Param("electionId") Long electionId, @Param("office") PublicOffice office,
      @Param("municipalityCode") String municipalityCode,
      @Param("approved") PoliticalState approved);

  @Query("select count(c) > 0 from CandidacyEntity c where c.election.id = :electionId "
      + "and c.publicOffice = :office and c.state <> :rejected "
      + "and (:municipalityCode is null or c.municipalityCode = :municipalityCode)")
  boolean hasActiveOffice(@Param("electionId") Long electionId, @Param("office") PublicOffice office,
      @Param("municipalityCode") String municipalityCode,
      @Param("rejected") PoliticalState rejected);

  boolean existsByElection_IdAndPublicOfficeAndState(Long electionId, PublicOffice office,
      PoliticalState state);
}

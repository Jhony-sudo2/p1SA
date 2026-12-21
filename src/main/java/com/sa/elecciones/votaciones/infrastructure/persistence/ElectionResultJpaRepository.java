package com.sa.elecciones.votaciones.infrastructure.persistence;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ElectionResultJpaRepository extends JpaRepository<ElectionResultJpaEntity, Long> {
  List<ElectionResultJpaEntity> findByElectionIdOrderByPublicOfficeAscScopeAscScopeCodeAsc(
      Long electionId);

  List<ElectionResultJpaEntity> findByElectionIdAndPublicationState(
      Long electionId, String publicationState);

  List<ElectionResultJpaEntity> findByElectionIdAndScopeAndScopeCodeOrderByPublicOfficeAsc(
      Long electionId, String scope, String scopeCode);

  Optional<ElectionResultJpaEntity> findByElectionIdAndPublicOfficeAndScopeAndScopeCode(
      Long electionId, String publicOffice, String scope, String scopeCode);

  boolean existsByElectionIdAndPublicationState(Long electionId, String publicationState);

  long countByElectionIdAndPublicationState(Long electionId, String publicationState);

  @Modifying(clearAutomatically = true, flushAutomatically = true)
  @Query(
      "update ElectionResultJpaEntity result "
          + "set result.publicationState = :newState, result.publishedAt = :publishedAt "
          + "where result.electionId = :electionId "
          + "and result.publicationState = :expectedState")
  int updatePublicationState(
      @Param("electionId") Long electionId,
      @Param("expectedState") String expectedState,
      @Param("newState") String newState,
      @Param("publishedAt") OffsetDateTime publishedAt);
}

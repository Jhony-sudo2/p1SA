package com.sa.elecciones.votaciones.infrastructure.persistence;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public class ElectionResultsPersistenceAdapter {
  private static final String UNPUBLISHED = "SIN_PUBLICAR";
  private static final String PRELIMINARY = "PRELIMINAR";
  private static final String FINAL = "DEFINITIVO";

  private final ElectionResultJpaRepository results;
  private final ElectionResultDetailJpaRepository details;

  public ElectionResultsPersistenceAdapter(
      ElectionResultJpaRepository results, ElectionResultDetailJpaRepository details) {
    this.results = results;
    this.details = details;
  }

  @Transactional
  public List<ElectionResultJpaEntity> saveCalculatedResults(
      List<ElectionResultJpaEntity> calculatedResults) {
    return results.saveAll(calculatedResults);
  }

  @Transactional(readOnly = true)
  public List<ElectionResultJpaEntity> findResultsByElection(Long electionId) {
    return results.findByElectionIdOrderByPublicOfficeAscScopeAscScopeCodeAsc(electionId);
  }

  @Transactional(readOnly = true)
  public List<ElectionResultJpaEntity> findResultsByPublicationState(
      Long electionId, String publicationState) {
    return results.findByElectionIdAndPublicationState(electionId, publicationState);
  }

  @Transactional(readOnly = true)
  public Optional<ElectionResultJpaEntity> findResultsByScope(
      Long electionId, String publicOffice, String scope, String scopeCode) {
    return results.findByElectionIdAndPublicOfficeAndScopeAndScopeCode(
        electionId, publicOffice, scope, scopeCode);
  }

  @Transactional(readOnly = true)
  public List<ElectionResultDetailJpaEntity> findDetails(Long electionResultId) {
    return details.findByElectionResult_Id(electionResultId);
  }

  @Transactional
  public int publishPreliminaryResults(Long electionId, OffsetDateTime publishedAt) {
    return results.updatePublicationState(electionId, UNPUBLISHED, PRELIMINARY, publishedAt);
  }

  @Transactional
  public int publishFinalResults(Long electionId, OffsetDateTime publishedAt) {
    return results.updatePublicationState(electionId, PRELIMINARY, FINAL, publishedAt);
  }
}

package com.sa.elecciones.votaciones.infrastructure.persistence;

import com.sa.elecciones.elections.domain.PublicOffice;
import com.sa.elecciones.votaciones.application.model.ElectionResultData;
import com.sa.elecciones.votaciones.application.model.ElectionResultDetailData;
import com.sa.elecciones.votaciones.application.port.out.IElectionResultsRepository;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public class ElectionResultsPersistenceAdapter implements IElectionResultsRepository {
  private static final String UNPUBLISHED = "SIN_PUBLICAR";
  private static final String PRELIMINARY = "PRELIMINAR";
  private static final String FINAL = "DEFINITIVO";

  private final ElectionResultJpaRepository results;
  public ElectionResultsPersistenceAdapter(ElectionResultJpaRepository results) {
    this.results = results;
  }

  @Transactional
  @Override
  public List<ElectionResultData> saveCalculatedResults(List<ElectionResultData> calculatedResults) {
    List<ElectionResultJpaEntity> entities = calculatedResults.stream().map(this::toEntity).toList();
    return results.saveAll(entities).stream().map(this::toData).toList();
  }

  @Override
  @Transactional(readOnly = true)
  public List<ElectionResultData> findByElectionAndScope(
      Long electionId, String scope, String scopeCode) {
    return results.findByElectionIdAndScopeAndScopeCodeOrderByPublicOfficeAsc(
        electionId, scope, scopeCode).stream().map(this::toData).toList();
  }

  @Override
  @Transactional(readOnly = true)
  public long countByElectionAndPublicationState(Long electionId, String publicationState) {
    return results.countByElectionIdAndPublicationState(electionId, publicationState);
  }

  @Override
  @Transactional
  public int publishPreliminaryResults(Long electionId, OffsetDateTime publishedAt) {
    return results.updatePublicationState(electionId, UNPUBLISHED, PRELIMINARY, publishedAt);
  }

  @Override
  @Transactional
  public int publishFinalResults(Long electionId, OffsetDateTime publishedAt) {
    return results.updatePublicationState(electionId, PRELIMINARY, FINAL, publishedAt);
  }

  private ElectionResultJpaEntity toEntity(ElectionResultData data) {
    ElectionResultJpaEntity entity = new ElectionResultJpaEntity();
    entity.setId(data.id());
    entity.setElectionId(data.electionId());
    entity.setPublicOffice(data.publicOffice().name());
    entity.setScope(data.scope());
    entity.setScopeCode(data.scopeCode());
    entity.setBlankVotes(data.blankVotes());
    entity.setBlankPercentage(data.blankPercentage());
    entity.setTotalVotes(data.totalVotes());
    entity.setPublicationState(data.publicationState());
    entity.setCalculatedAt(data.calculatedAt());
    entity.setPublishedAt(data.publishedAt());
    for (ElectionResultDetailData detailData : data.details()) {
      ElectionResultDetailJpaEntity detail = new ElectionResultDetailJpaEntity();
      detail.setCandidacyId(detailData.candidacyId());
      detail.setVotes(detailData.votes());
      detail.setPercentage(detailData.percentage());
      entity.addDetail(detail);
    }
    return entity;
  }

  private ElectionResultData toData(ElectionResultJpaEntity entity) {
    List<ElectionResultDetailData> detailData = new ArrayList<>();
    for (ElectionResultDetailJpaEntity detail : entity.getDetails()) {
      detailData.add(new ElectionResultDetailData(
          detail.getCandidacyId(), detail.getVotes(), detail.getPercentage()));
    }
    return new ElectionResultData(
        entity.getId(),
        entity.getElectionId(),
        PublicOffice.valueOf(entity.getPublicOffice()),
        entity.getScope(),
        entity.getScopeCode(),
        entity.getBlankVotes(),
        entity.getBlankPercentage(),
        entity.getTotalVotes(),
        entity.getPublicationState(),
        entity.getCalculatedAt(),
        entity.getPublishedAt(),
        detailData);
  }
}

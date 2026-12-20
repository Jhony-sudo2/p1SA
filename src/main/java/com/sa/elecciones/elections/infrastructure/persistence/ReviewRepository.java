package com.sa.elecciones.elections.infrastructure.persistence;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReviewRepository extends JpaRepository<ReviewHistoryEntity, Long> {
  List<ReviewHistoryEntity> findByPoliticalParty_IdOrderByReviewedAtAsc(Long partyId);

  List<ReviewHistoryEntity> findByCandidacy_IdOrderByReviewedAtAsc(Long candidacyId);
}

package com.sa.elecciones.votaciones.infrastructure.persistence;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BallotSelectionJpaRepository
    extends JpaRepository<BallotSelectionJpaEntity, Long> {
  List<BallotSelectionJpaEntity> findByBallot_Id(Long ballotId);

  long countByBallot_ElectionId(Long electionId);

  @Query(
      "select ballot.municipalityCode as municipalityCode, "
          + "selection.publicOffice as publicOffice, "
          + "selection.candidacyId as candidacyId, "
          + "selection.blank as blank, count(selection.id) as voteCount "
          + "from BallotSelectionJpaEntity selection "
          + "join selection.ballot ballot "
          + "where ballot.electionId = :electionId "
          + "group by ballot.municipalityCode, selection.publicOffice, "
          + "selection.candidacyId, selection.blank")
  List<BallotSelectionTallyProjection> tallyByElectionId(
      @Param("electionId") Long electionId);
}

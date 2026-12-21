package com.sa.elecciones.votaciones.infrastructure.persistence;

import com.sa.elecciones.elections.domain.PublicOffice;
import com.sa.elecciones.votaciones.application.model.BallotSelectionCountData;
import com.sa.elecciones.votaciones.application.model.BallotSelectionData;
import com.sa.elecciones.votaciones.application.model.ParticipationCountData;
import com.sa.elecciones.votaciones.application.model.VoterParticipationData;
import com.sa.elecciones.votaciones.feat.castvote.application.port.out.ICastVoteRepository;
import com.sa.elecciones.votaciones.feat.closetally.application.port.out.ICloseAndTallyRepository;
import com.sa.elecciones.votaciones.feat.consultparticipation.application.port.out.IConsultParticipationRepository;
import java.util.List;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public class VotacionesPersistenceAdapter implements ICastVoteRepository,
    ICloseAndTallyRepository, IConsultParticipationRepository {
  private final ElectoralRegistrationJpaRepository registrations;
  private final VoterParticipationJpaRepository participation;
  private final BallotJpaRepository ballots;
  private final BallotSelectionJpaRepository selections;

  public VotacionesPersistenceAdapter(
      ElectoralRegistrationJpaRepository registrations,
      VoterParticipationJpaRepository participation,
      BallotJpaRepository ballots,
      BallotSelectionJpaRepository selections) {
    this.registrations = registrations;
    this.participation = participation;
    this.ballots = ballots;
    this.selections = selections;
  }

  @Override
  @Transactional(readOnly = true)
  public boolean hasVoterParticipated(Long electionId, Long userId) {
    return participation.existsByElectionIdAndUserId(electionId, userId);
  }

  @Override
  @Transactional
  public void saveParticipationAndAnonymousBallot(
      VoterParticipationData participationData,
      String municipalityCode,
      List<BallotSelectionData> selectionData) {
    VoterParticipationJpaEntity participationEntity = new VoterParticipationJpaEntity();
    participationEntity.setElectionId(participationData.electionId());
    participationEntity.setUserId(participationData.userId());
    participationEntity.setElectoralTableId(participationData.electoralTableId());
    participationEntity.setVotedAt(participationData.votedAt());
    participation.saveAndFlush(participationEntity);

    BallotJpaEntity ballot = new BallotJpaEntity();
    ballot.setElectionId(participationData.electionId());
    ballot.setMunicipalityCode(municipalityCode);
    for (BallotSelectionData selectionDataItem : selectionData) {
      BallotSelectionJpaEntity selection = new BallotSelectionJpaEntity();
      selection.setPublicOffice(selectionDataItem.publicOffice().name());
      selection.setCandidacyId(selectionDataItem.candidacyId());
      selection.setBlank(selectionDataItem.blank());
      ballot.addSelection(selection);
    }
    ballots.saveAndFlush(ballot);
  }

  @Override
  @Transactional(readOnly = true)
  public List<ParticipationCountData> findParticipationCounts(Long electionId) {
    return registrations.findParticipationCounts(electionId).stream()
        .map(row -> new ParticipationCountData(
            row.getDepartmentCode(), row.getMunicipalityCode(),
            row.getRegisteredVoters(), row.getParticipants()))
        .toList();
  }

  @Override
  @Transactional(readOnly = true)
  public List<BallotSelectionCountData> findSelectionCounts(Long electionId) {
    return selections.tallyByElectionId(electionId).stream()
        .map(row -> new BallotSelectionCountData(
            row.getMunicipalityCode(), PublicOffice.valueOf(row.getPublicOffice()),
            row.getCandidacyId(), Boolean.TRUE.equals(row.getBlank()), row.getVoteCount()))
        .toList();
  }

  @Override
  @Transactional(readOnly = true)
  public long countAcceptedBallots(Long electionId) {
    return ballots.countByElectionId(electionId);
  }

  @Override
  @Transactional(readOnly = true)
  public long countAcceptedBallotsByMunicipality(Long electionId, String municipalityCode) {
    return ballots.countByElectionIdAndMunicipalityCode(electionId, municipalityCode);
  }
}

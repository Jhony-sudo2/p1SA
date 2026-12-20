package com.sa.elecciones.votaciones.infrastructure.persistence;

import jakarta.persistence.EntityManager;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public class VotacionesPersistenceAdapter {
  private final ElectoralRegistrationJpaRepository registrations;
  private final VoterParticipationJpaRepository participation;
  private final BallotJpaRepository ballots;
  private final BallotSelectionJpaRepository selections;
  private final EntityManager entityManager;

  public VotacionesPersistenceAdapter(
      ElectoralRegistrationJpaRepository registrations,
      VoterParticipationJpaRepository participation,
      BallotJpaRepository ballots,
      BallotSelectionJpaRepository selections,
      EntityManager entityManager) {
    this.registrations = registrations;
    this.participation = participation;
    this.ballots = ballots;
    this.selections = selections;
    this.entityManager = entityManager;
  }

  @Transactional(readOnly = true)
  public Optional<ElectoralRegistrationJpaEntity> findRegistration(Long electionId, Long userId) {
    return registrations.findByElectionIdAndUserId(electionId, userId);
  }

  @Transactional(readOnly = true)
  public List<ElectoralRegistrationJpaEntity> findRegistrationsByElection(Long electionId) {
    return registrations.findByElectionId(electionId);
  }

  @Transactional(readOnly = true)
  public List<ElectoralRegistrationJpaEntity> findRegistrationsByTable(
      Long electionId, Long electoralTableId) {
    return registrations.findByElectionIdAndElectoralTableId(electionId, electoralTableId);
  }

  @Transactional(readOnly = true)
  public List<ElectoralRegistrationJpaEntity> findRegistrationsByMunicipality(
      Long electionId, String municipalityCode) {
    return registrations.findByElectionIdAndMunicipalityCode(electionId, municipalityCode);
  }

  @Transactional
  public Optional<ElectoralRegistrationJpaEntity> registerIfTableHasCapacity(
      ElectoralRegistrationJpaEntity registration, int capacity) {
    if (capacity < 1) {
      return Optional.empty();
    }

    entityManager
        .createNativeQuery("select pg_advisory_xact_lock(cast(:tableId as bigint))")
        .setParameter("tableId", registration.getElectoralTableId())
        .getSingleResult();

    long registeredCount =
        registrations.countByElectionIdAndElectoralTableId(
            registration.getElectionId(), registration.getElectoralTableId());
    if (registeredCount >= capacity) {
      return Optional.empty();
    }
    return Optional.of(registrations.save(registration));
  }

  @Transactional(readOnly = true)
  public boolean hasVoterParticipated(Long electionId, Long userId) {
    return participation.existsByElectionIdAndUserId(electionId, userId);
  }

  @Transactional(readOnly = true)
  public Optional<VoterParticipationJpaEntity> findParticipation(Long electionId, Long userId) {
    return participation.findByElectionIdAndUserId(electionId, userId);
  }

  @Transactional(readOnly = true)
  public long countParticipation(Long electionId) {
    return participation.countByElectionId(electionId);
  }

  @Transactional(readOnly = true)
  public long countParticipationByTable(Long electionId, Long electoralTableId) {
    return participation.countByElectionIdAndElectoralTableId(electionId, electoralTableId);
  }

  @Transactional
  public BallotJpaEntity saveParticipationAndBallot(
      VoterParticipationJpaEntity voterParticipation, BallotJpaEntity ballot) {
    participation.save(voterParticipation);
    return ballots.save(ballot);
  }

  @Transactional(readOnly = true)
  public List<BallotJpaEntity> findBallots(Long electionId) {
    return ballots.findByElectionId(electionId);
  }

  @Transactional(readOnly = true)
  public List<BallotSelectionJpaEntity> findSelections(Long ballotId) {
    return selections.findByBallot_Id(ballotId);
  }

  @Transactional(readOnly = true)
  public List<BallotSelectionTallyProjection> tallySelections(Long electionId) {
    return selections.tallyByElectionId(electionId);
  }

  @Transactional(readOnly = true)
  public long countBallots(Long electionId) {
    return ballots.countByElectionId(electionId);
  }

  @Transactional(readOnly = true)
  public long countBallotsByMunicipality(Long electionId, String municipalityCode) {
    return ballots.countByElectionIdAndMunicipalityCode(electionId, municipalityCode);
  }
}

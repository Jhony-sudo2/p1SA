package com.sa.elecciones.elections.infrastructure.persistence;

import com.sa.elecciones.elections.application.api.IElection;
import com.sa.elecciones.elections.application.exception.ElectionNotFoundException;
import com.sa.elecciones.elections.application.model.CandidacyData;
import com.sa.elecciones.elections.application.model.ElectionChangeData;
import com.sa.elecciones.elections.application.model.ElectionData;
import com.sa.elecciones.elections.application.model.ElectoralTableData;
import com.sa.elecciones.elections.application.model.PartyData;
import com.sa.elecciones.elections.application.model.PollingStationData;
import com.sa.elecciones.elections.application.model.ReviewHistoryData;
import com.sa.elecciones.elections.application.port.out.ICandidacyRepository;
import com.sa.elecciones.elections.application.port.out.IElectionRepository;
import com.sa.elecciones.elections.application.port.out.IPartyRepository;
import com.sa.elecciones.elections.application.port.out.IPollingStationRepository;
import com.sa.elecciones.elections.application.port.out.IReviewHistoryRepository;
import com.sa.elecciones.elections.domain.ElectionState;
import com.sa.elecciones.elections.domain.PoliticalState;
import com.sa.elecciones.elections.domain.PublicOffice;
import com.sa.elecciones.elections.features.changeelectionstate.application.port.out.IChangeElectionStateRepository;
import com.sa.elecciones.elections.features.consultcatalog.application.port.out.IConsultElectionCatalogRepository;
import com.sa.elecciones.elections.features.createelection.application.port.out.ICreateElectionRepository;
import com.sa.elecciones.elections.features.managepollingstations.application.port.out.IManagePollingStationsRepository;
import com.sa.elecciones.elections.features.managetables.application.port.out.IManageElectoralTablesRepository;
import com.sa.elecciones.elections.features.trackcandidacy.application.port.out.ITrackCandidacyRepository;
import com.sa.elecciones.elections.features.trackparty.application.port.out.ITrackPartyRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public class ElectionPersistenceAdapter implements IElectionRepository, IPartyRepository,
    ICandidacyRepository, IReviewHistoryRepository, IPollingStationRepository,
    ICreateElectionRepository, IChangeElectionStateRepository, IConsultElectionCatalogRepository,
    IManagePollingStationsRepository, IManageElectoralTablesRepository,
    ITrackPartyRepository, ITrackCandidacyRepository, IElection {
  private final ElectionRepository elections;
  private final PoliticalPartyRepository parties;
  private final CandidacyRepository candidacies;
  private final ReviewRepository reviews;
  private final ElectionChangeRepository changes;
  private final PollingStationRepository stations;
  private final ElectoralTableRepository tables;

  public ElectionPersistenceAdapter(ElectionRepository elections, PoliticalPartyRepository parties,
      CandidacyRepository candidacies, ReviewRepository reviews, ElectionChangeRepository changes,
      PollingStationRepository stations, ElectoralTableRepository tables) {
    this.elections = elections;
    this.parties = parties;
    this.candidacies = candidacies;
    this.reviews = reviews;
    this.changes = changes;
    this.stations = stations;
    this.tables = tables;
  }

  @Override
  @Transactional(readOnly = true)
  public Optional<ElectionData> findElectionByCode(String code) {
    return elections.findByCode(code).map(this::toData);
  }

  @Override
  @Transactional
  public Optional<ElectionData> findElectionByCodeForUpdate(String code) {
    return elections.findByCodeForUpdate(code).map(this::toData);
  }

  @Override
  @Transactional(readOnly = true)
  public Optional<ElectionData> findElectionById(Long id) {
    return elections.findById(id).map(this::toData);
  }

  @Override
  @Transactional
  public Optional<ElectionData> findElectionByIdForUpdate(Long id) {
    return elections.findByIdForUpdate(id).map(this::toData);
  }

  @Override
  public boolean existsElectionByCode(String code) {
    return elections.existsByCodeIgnoreCase(code);
  }

  @Override
  public boolean existsUnpublishedElection() {
    return elections.existsByStateNot(ElectionState.PUBLICADA);
  }

  @Override
  @Transactional
  public ElectionData saveElection(ElectionData data) {
    ElectionEntity entity = data.id() == null ? new ElectionEntity()
        : elections.findById(data.id()).orElseThrow(() -> new ElectionNotFoundException("Election not found"));
    entity.setCode(data.code());
    entity.setName(data.name());
    entity.setPartyRegistrationDeadline(data.partyRegistrationDeadline());
    entity.setCandidacyRegistrationDeadline(data.candidacyRegistrationDeadline());
    entity.setVoterRegistrationDeadline(data.voterRegistrationDeadline());
    entity.setStartDate(data.startDate());
    entity.setEndDate(data.endDate());
    entity.setCreatedAt(data.createdAt());
    entity.setUpdatedAt(data.updatedAt());
    entity.setState(data.state());
    return toData(elections.save(entity));
  }

  @Override
  @Transactional
  public ElectionChangeData saveElectionChange(ElectionChangeData data) {
    ElectionChangeEntity entity = new ElectionChangeEntity();
    entity.setElection(elections.findById(data.electionId())
        .orElseThrow(() -> new ElectionNotFoundException("Election not found")));
    entity.setPreviousState(data.previousState());
    entity.setNewState(data.newState());
    entity.setChangedAt(data.changedAt());
    entity.setChangedByUserId(data.changedByUserId());
    ElectionChangeEntity saved = changes.save(entity);
    return new ElectionChangeData(saved.getId(), data.electionId(), saved.getPreviousState(),
        saved.getNewState(), saved.getChangedByUserId(), saved.getChangedAt());
  }

  @Override
  @Transactional(readOnly = true)
  public Optional<PartyData> findPartyById(Long id) {
    return parties.findById(id).map(this::toData);
  }

  @Override
  @Transactional(readOnly = true)
  public List<PartyData> findPartiesByOwner(Long userId) {
    return parties.findByCreatedByUserIdOrderByCreatedAtDesc(userId).stream().map(this::toData).toList();
  }

  @Override
  @Transactional(readOnly = true)
  public List<PartyData> findPartiesByElectionCode(String electionCode) {
    return parties.findByElection_CodeOrderByCreatedAtDesc(electionCode).stream().map(this::toData).toList();
  }

  @Override
  public boolean existsActiveName(String code, String name, Long excludingId) {
    return parties.existsActiveName(code, name, PoliticalState.RECHAZADO, excludingId);
  }

  @Override
  public boolean existsActiveAcronym(String code, String acronym, Long excludingId) {
    return parties.existsActiveAcronym(code, acronym, PoliticalState.RECHAZADO, excludingId);
  }

  @Override
  public boolean existsActiveRepresentative(String code, Long userId, Long excludingId) {
    return parties.existsActiveRepresentative(code, userId, PoliticalState.RECHAZADO, excludingId);
  }

  @Override
  @Transactional
  public PartyData saveParty(PartyData data) {
    PoliticalPartyEntity entity = data.id() == null ? new PoliticalPartyEntity()
        : parties.findById(data.id()).orElseThrow(() -> new ElectionNotFoundException("Party not found"));
    entity.setElection(elections.findById(data.electionId())
        .orElseThrow(() -> new ElectionNotFoundException("Election not found")));
    entity.setCode(data.code());
    entity.setCreatedByUserId(data.createdByUserId());
    entity.setName(data.name());
    entity.setAcronym(data.acronym());
    entity.setLogoFileId(data.logoFileId());
    entity.setDocumentationFileId(data.documentationFileId());
    entity.setPhone(data.phone());
    entity.setState(data.state());
    entity.setCreatedAt(data.createdAt());
    entity.setUpdatedAt(data.updatedAt());
    return toData(parties.save(entity));
  }

  @Override
  @Transactional(readOnly = true)
  public Optional<CandidacyData> findCandidacyById(Long id) {
    return candidacies.findById(id).map(this::toData);
  }

  @Override
  @Transactional(readOnly = true)
  public List<CandidacyData> findCandidaciesByOwner(Long userId) {
    return candidacies.findByCreatedByUserIdOrderByCreatedAtDesc(userId).stream()
        .map(this::toData).toList();
  }

  @Override
  @Transactional(readOnly = true)
  public List<CandidacyData> findCandidaciesByElectionCode(String electionCode) {
    return candidacies.findByElection_CodeOrderByCreatedAtDesc(electionCode).stream()
        .map(this::toData).toList();
  }

  @Override
  public boolean existsActiveCandidate(Long electionId, String cui, Long excludingId) {
    return candidacies.existsActiveCandidate(electionId, cui, PoliticalState.RECHAZADO, excludingId);
  }

  @Override
  public boolean existsActiveOffice(Long electionId, Long partyId, PublicOffice office,
      String municipalityCode, Long excludingId) {
    return candidacies.existsActiveOffice(electionId, partyId, office, municipalityCode,
        PoliticalState.RECHAZADO, excludingId);
  }

  @Override
  public boolean hasApprovedOffice(Long electionId, PublicOffice office, String municipalityCode) {
    return candidacies.hasApprovedOffice(electionId, office, municipalityCode, PoliticalState.APROBADO);
  }

  @Override
  public boolean hasActiveOffice(Long electionId, PublicOffice office, String municipalityCode) {
    return candidacies.hasActiveOffice(electionId, office, municipalityCode, PoliticalState.RECHAZADO);
  }

  @Override
  public boolean hasApprovedPresidency(Long electionId) {
    return candidacies.existsByElection_IdAndPublicOfficeAndState(electionId,
        PublicOffice.PRESIDENCIA, PoliticalState.APROBADO);
  }

  @Override
  @Transactional
  public CandidacyData saveCandidacy(CandidacyData data) {
    CandidacyEntity entity = data.id() == null ? new CandidacyEntity()
        : candidacies.findById(data.id()).orElseThrow(() -> new ElectionNotFoundException("Candidacy not found"));
    entity.setElection(elections.findById(data.electionId())
        .orElseThrow(() -> new ElectionNotFoundException("Election not found")));
    entity.setPoliticalParty(parties.findById(data.politicalPartyId())
        .orElseThrow(() -> new ElectionNotFoundException("Party not found")));
    entity.setCreatedByUserId(data.createdByUserId());
    entity.setCandidateCui(data.candidateCui());
    entity.setPublicOffice(data.publicOffice());
    entity.setMunicipalityCode(data.municipalityCode());
    entity.setPhotoFileId(data.photoFileId());
    entity.setLegalDocumentFileId(data.legalDocumentFileId());
    entity.setState(data.state());
    entity.setCreatedAt(data.createdAt());
    entity.setUpdatedAt(data.updatedAt());
    return toData(candidacies.save(entity));
  }

  @Override
  @Transactional(readOnly = true)
  public List<ReviewHistoryData> findReviewHistoryByPartyId(Long partyId) {
    return reviews.findByPoliticalParty_IdOrderByReviewedAtAsc(partyId).stream()
        .map(this::toData).toList();
  }

  @Override
  @Transactional(readOnly = true)
  public List<ReviewHistoryData> findReviewHistoryByCandidacyId(Long candidacyId) {
    return reviews.findByCandidacy_IdOrderByReviewedAtAsc(candidacyId).stream()
        .map(this::toData).toList();
  }

  @Override
  @Transactional
  public ReviewHistoryData saveReviewHistory(ReviewHistoryData data) {
    ReviewHistoryEntity entity = new ReviewHistoryEntity();
    if (data.partyId() != null) {
      entity.setPoliticalParty(parties.findById(data.partyId())
          .orElseThrow(() -> new ElectionNotFoundException("Party not found")));
    }
    if (data.candidacyId() != null) {
      entity.setCandidacy(candidacies.findById(data.candidacyId())
          .orElseThrow(() -> new ElectionNotFoundException("Candidacy not found")));
    }
    entity.setPreviousState(data.previousState());
    entity.setNewState(data.newState());
    entity.setReason(data.reason());
    entity.setReviewedByUserId(data.reviewedByUserId());
    entity.setReviewedAt(data.reviewedAt());
    ReviewHistoryEntity saved = reviews.save(entity);
    return new ReviewHistoryData(saved.getId(), data.partyId(), data.candidacyId(),
        saved.getPreviousState(), saved.getNewState(), saved.getReason(),
        saved.getReviewedByUserId(), saved.getReviewedAt());
  }

  @Override
  @Transactional(readOnly = true)
  public Optional<PollingStationData> findStationById(Long id) {
    return stations.findById(id).map(this::toData);
  }

  @Override
  @Transactional(readOnly = true)
  public List<PollingStationData> findStationsByElectionCode(String code) {
    return stations.findByElection_CodeOrderByCodeAsc(code).stream().map(this::toData).toList();
  }

  @Override
  @Transactional(readOnly = true)
  public List<PollingStationData> findStationsByElectionId(Long id) {
    return stations.findByElection_IdOrderByCodeAsc(id).stream().map(this::toData).toList();
  }

  @Override
  public boolean existsByElectionAndCode(Long electionId, String code, Long excludingId) {
    return stations.existsByElectionAndCode(electionId, code, excludingId);
  }

  @Override
  public boolean hasStationForMunicipality(Long electionId, String municipalityCode) {
    return stations.existsByElection_IdAndMunicipalityCode(electionId, municipalityCode);
  }

  @Override
  public boolean hasOtherStationForMunicipality(Long electionId, String municipalityCode, Long excludingId) {
    return stations.existsOtherByMunicipality(electionId, municipalityCode, excludingId);
  }

  @Override
  public boolean hasAnyStation(Long electionId) {
    return !stations.findByElection_IdOrderByCodeAsc(electionId).isEmpty();
  }

  @Override
  @Transactional(readOnly = true)
  public boolean everyStationHasTable(Long electionId) {
    List<PollingStationEntity> electionStations = stations.findByElection_IdOrderByCodeAsc(electionId);
    return !electionStations.isEmpty()
        && electionStations.stream().allMatch(station -> tables.existsByPollingStation_Id(station.getId()));
  }

  @Override
  @Transactional
  public PollingStationData saveStation(PollingStationData data) {
    PollingStationEntity entity = data.id() == null ? new PollingStationEntity()
        : stations.findById(data.id()).orElseThrow(() -> new ElectionNotFoundException("Polling station not found"));
    entity.setElection(elections.findById(data.electionId())
        .orElseThrow(() -> new ElectionNotFoundException("Election not found")));
    entity.setCode(data.code());
    entity.setName(data.name());
    entity.setAddress(data.address());
    entity.setDepartmentCode(data.departmentCode());
    entity.setMunicipalityCode(data.municipalityCode());
    entity.setCreatedAt(data.createdAt());
    entity.setUpdatedAt(data.updatedAt());
    return toData(stations.save(entity));
  }

  @Override
  @Transactional
  public void deleteStationById(Long id) {
    stations.deleteById(id);
  }

  @Override
  @Transactional(readOnly = true)
  public Optional<ElectoralTableData> findTableById(Long id) {
    return tables.findById(id).map(this::toData);
  }

  @Override
  @Transactional(readOnly = true)
  public List<ElectoralTableData> findTablesByStationId(Long stationId) {
    return tables.findByPollingStation_IdOrderByCodeAsc(stationId).stream().map(this::toData).toList();
  }

  @Override
  public boolean existsByStationAndCode(Long stationId, String code, Long excludingId) {
    return tables.existsByStationAndCode(stationId, code, excludingId);
  }

  @Override
  public boolean hasTables(Long stationId) {
    return tables.existsByPollingStation_Id(stationId);
  }

  @Override
  @Transactional
  public ElectoralTableData saveTable(ElectoralTableData data) {
    ElectoralTableEntity entity = data.id() == null ? new ElectoralTableEntity()
        : tables.findById(data.id()).orElseThrow(() -> new ElectionNotFoundException("Electoral table not found"));
    entity.setPollingStation(stations.findById(data.pollingStationId())
        .orElseThrow(() -> new ElectionNotFoundException("Polling station not found")));
    entity.setCode(data.code());
    entity.setCapacity(data.capacity());
    entity.setCreatedAt(data.createdAt());
    entity.setUpdatedAt(data.updatedAt());
    return toData(tables.save(entity));
  }

  @Override
  @Transactional
  public void deleteTableById(Long id) {
    tables.deleteById(id);
  }

  private ElectionData toData(ElectionEntity entity) {
    return new ElectionData(entity.getId(), entity.getCode(), entity.getName(),
        entity.getPartyRegistrationDeadline(), entity.getCandidacyRegistrationDeadline(),
        entity.getVoterRegistrationDeadline(), entity.getStartDate(), entity.getEndDate(),
        entity.getCreatedAt(), entity.getUpdatedAt(), entity.getState());
  }

  private PartyData toData(PoliticalPartyEntity entity) {
    return new PartyData(entity.getId(), entity.getElection().getId(), entity.getElection().getCode(),
        entity.getCode(), entity.getCreatedByUserId(), entity.getName(), entity.getAcronym(),
        entity.getLogoFileId(), entity.getDocumentationFileId(), entity.getPhone(), entity.getState(),
        entity.getCreatedAt(), entity.getUpdatedAt());
  }

  private CandidacyData toData(CandidacyEntity entity) {
    return new CandidacyData(entity.getId(), entity.getElection().getId(), entity.getElection().getCode(),
        entity.getPoliticalParty().getId(), entity.getPoliticalParty().getCode(),
        entity.getCreatedByUserId(), entity.getCandidateCui(), entity.getPublicOffice(),
        entity.getMunicipalityCode(), entity.getPhotoFileId(), entity.getLegalDocumentFileId(),
        entity.getState(), entity.getCreatedAt(), entity.getUpdatedAt());
  }

  private ReviewHistoryData toData(ReviewHistoryEntity entity) {
    return new ReviewHistoryData(entity.getId(),
        entity.getPoliticalParty() == null ? null : entity.getPoliticalParty().getId(),
        entity.getCandidacy() == null ? null : entity.getCandidacy().getId(),
        entity.getPreviousState(), entity.getNewState(), entity.getReason(),
        entity.getReviewedByUserId(), entity.getReviewedAt());
  }

  private PollingStationData toData(PollingStationEntity entity) {
    return new PollingStationData(entity.getId(), entity.getElection().getId(),
        entity.getElection().getCode(), entity.getCode(), entity.getName(), entity.getAddress(),
        entity.getDepartmentCode(), entity.getMunicipalityCode(), entity.getCreatedAt(), entity.getUpdatedAt());
  }

  private ElectoralTableData toData(ElectoralTableEntity entity) {
    return new ElectoralTableData(entity.getId(), entity.getPollingStation().getId(),
        entity.getPollingStation().getCode(), entity.getCode(), entity.getCapacity(),
        entity.getCreatedAt(), entity.getUpdatedAt());
  }

  @Override
  @Transactional(readOnly = true)
  public List<ElectoralTableData> findTablesByElectionIdAndMunicipalityCode(Long electionId, String municipalityCode) {
    List<ElectoralTableEntity> tablesList = tables.findByPollingStation_Election_IdAndPollingStation_MunicipalityCodeAndCapacityGreaterThanOrderByIdAsc(
        electionId, municipalityCode, 0);
    return tablesList.stream().map(this::toData).toList();
  }

  @Override
  @Transactional(readOnly = true)
  public List<ElectoralTableData> findTablesByElectionId(Long electionId) {
    return tables.findByPollingStation_Election_IdOrderByIdAsc(electionId).stream()
        .map(this::toData)
        .toList();
  }

  @Override
  @Transactional(readOnly = true)
  public List<CandidacyData> findApprovedCandidaciesByElectionId(Long electionId) {
    return candidacies.findByElection_IdAndStateOrderByPublicOfficeAscMunicipalityCodeAscIdAsc(
            electionId, PoliticalState.APROBADO)
        .stream()
        .map(this::toData)
        .toList();
  }

  @Override
  @Transactional
  public boolean reserveAvailableSeat(Long electionId, Long electoralTableId) {
    return tables.reserveAvailableSeat(electionId, electoralTableId) == 1;
  }

}

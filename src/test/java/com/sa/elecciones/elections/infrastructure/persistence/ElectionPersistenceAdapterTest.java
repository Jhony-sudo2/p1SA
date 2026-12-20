package com.sa.elecciones.elections.infrastructure.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.when;

import com.sa.elecciones.elections.application.exception.ElectionNotFoundException;
import com.sa.elecciones.elections.application.model.CandidacyData;
import com.sa.elecciones.elections.application.model.ElectionChangeData;
import com.sa.elecciones.elections.application.model.ElectionData;
import com.sa.elecciones.elections.application.model.ElectoralTableData;
import com.sa.elecciones.elections.application.model.PartyData;
import com.sa.elecciones.elections.application.model.PollingStationData;
import com.sa.elecciones.elections.application.model.ReviewHistoryData;
import com.sa.elecciones.elections.domain.ElectionState;
import com.sa.elecciones.elections.domain.PoliticalState;
import com.sa.elecciones.elections.domain.PublicOffice;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ElectionPersistenceAdapterTest {
  private static final OffsetDateTime NOW = OffsetDateTime.parse("2026-12-01T10:00:00-06:00");

  @Mock private ElectionRepository elections;
  @Mock private PoliticalPartyRepository parties;
  @Mock private CandidacyRepository candidacies;
  @Mock private ReviewRepository reviews;
  @Mock private ElectionChangeRepository changes;
  @Mock private PollingStationRepository stations;
  @Mock private ElectoralTableRepository tables;
  @InjectMocks private ElectionPersistenceAdapter adapter;

  private ElectionEntity election;
  private PoliticalPartyEntity party;
  private CandidacyEntity candidacy;
  private PollingStationEntity station;
  private ElectoralTableEntity table;

  @BeforeEach
  void setUp() {
    election = electionEntity(1L);
    party = partyEntity(10L, election);
    candidacy = candidacyEntity(20L, election, party);
    station = stationEntity(30L, election);
    table = tableEntity(40L, station);
  }

  @Test
  void findsElectionByCodeAndIdAndMapsAllElections() {
    when(elections.findByCode("ELEC-2027")).thenReturn(Optional.of(election));
    when(elections.findById(1L)).thenReturn(Optional.of(election));
    when(elections.findAll()).thenReturn(List.of(election));

    assertEquals("ELEC-2027", adapter.findElectionByCode("ELEC-2027").orElseThrow().code());
    assertEquals(1L, adapter.findElectionById(1L).orElseThrow().id());
    assertEquals(1, adapter.findAllElections().size());
    assertTrue(adapter.findElectionByCode("missing").isEmpty());
  }

  @Test
  void forwardsElectionExistenceChecksAndSavesNewOrExistingElection() {
    when(elections.existsByCodeIgnoreCase("ELEC-2027")).thenReturn(true);
    when(elections.existsByStateNot(ElectionState.PUBLICADA)).thenReturn(false);
    when(elections.save(any(ElectionEntity.class))).thenAnswer(invocation -> {
      ElectionEntity saved = invocation.getArgument(0);
      saved.setId(1L);
      return saved;
    });
    when(elections.findById(1L)).thenReturn(Optional.of(election));

    assertTrue(adapter.existsElectionByCode("ELEC-2027"));
    assertFalse(adapter.existsUnpublishedElection());
    ElectionData created = adapter.saveElection(electionData(null));
    ElectionData updated = adapter.saveElection(electionData(1L));

    assertEquals(1L, created.id());
    assertEquals("ELEC-2027", updated.code());
    verify(elections, times(2)).save(any(ElectionEntity.class));
  }

  @Test
  void updatingElectionRequiresExistingRecord() {
    when(elections.findById(99L)).thenReturn(Optional.empty());
    assertThrows(ElectionNotFoundException.class, () -> adapter.saveElection(electionData(99L)));
  }

  @Test
  void savesElectionChangesAndRequiresElection() {
    when(elections.findById(1L)).thenReturn(Optional.of(election));
    when(changes.save(any(ElectionChangeEntity.class))).thenAnswer(invocation -> {
      ElectionChangeEntity saved = invocation.getArgument(0);
      saved.setId(5L);
      return saved;
    });
    ElectionChangeData change = new ElectionChangeData(null, 1L, ElectionState.CONFIGURACION,
        ElectionState.PUBLICADA, 7L, NOW);

    ElectionChangeData saved = adapter.saveElectionChange(change);
    assertEquals(5L, saved.id());
    assertEquals(1L, saved.electionId());
    assertEquals(ElectionState.PUBLICADA, saved.newState());

    when(elections.findById(2L)).thenReturn(Optional.empty());
    ElectionChangeData missing = new ElectionChangeData(null, 2L, ElectionState.CONFIGURACION,
        ElectionState.PUBLICADA, 7L, NOW);
    assertThrows(ElectionNotFoundException.class, () -> adapter.saveElectionChange(missing));
  }

  @Test
  void findsPartiesAndForwardsActivePartyChecks() {
    when(parties.findById(10L)).thenReturn(Optional.of(party));
    when(parties.findByCreatedByUserIdOrderByCreatedAtDesc(7L)).thenReturn(List.of(party));
    when(parties.findByElection_CodeOrderByCreatedAtDesc("ELEC-2027")).thenReturn(List.of(party));
    when(parties.findAllByOrderByCreatedAtDesc()).thenReturn(List.of(party));
    when(parties.existsActiveName("ELEC-2027", "Partido Uno", PoliticalState.RECHAZADO, null))
        .thenReturn(true);
    when(parties.existsActiveAcronym("ELEC-2027", "P1", PoliticalState.RECHAZADO, 10L))
        .thenReturn(false);
    when(parties.existsActiveRepresentative("ELEC-2027", 7L, PoliticalState.RECHAZADO, null))
        .thenReturn(true);

    assertEquals("Partido Uno", adapter.findPartyById(10L).orElseThrow().name());
    assertEquals(1, adapter.findPartiesByOwner(7L).size());
    assertEquals(1, adapter.findPartiesByElectionCode("ELEC-2027").size());
    assertEquals(1, adapter.findAllParties().size());
    assertTrue(adapter.existsActiveName("ELEC-2027", "Partido Uno", null));
    assertFalse(adapter.existsActiveAcronym("ELEC-2027", "P1", 10L));
    assertTrue(adapter.existsActiveRepresentative("ELEC-2027", 7L, null));
  }

  @Test
  void savesAndDeletesPartyAndReportsMissingRelations() {
    when(elections.findById(1L)).thenReturn(Optional.of(election));
    when(parties.findById(10L)).thenReturn(Optional.of(party));
    when(parties.save(any(PoliticalPartyEntity.class))).thenAnswer(invocation -> {
      PoliticalPartyEntity saved = invocation.getArgument(0);
      saved.setId(10L);
      return saved;
    });

    assertEquals("PAR-001", adapter.saveParty(partyData(null)).code());
    assertEquals("PAR-001", adapter.saveParty(partyData(10L)).code());
    adapter.deletePartyById(10L);
    verify(parties).deleteById(10L);

    when(elections.findById(2L)).thenReturn(Optional.empty());
    assertThrows(ElectionNotFoundException.class, () -> adapter.saveParty(partyDataForElection(2L)));
    when(parties.findById(99L)).thenReturn(Optional.empty());
    assertThrows(ElectionNotFoundException.class, () -> adapter.saveParty(partyData(99L)));
  }

  @Test
  void findsCandidaciesAndForwardsCandidateAndOfficeChecks() {
    when(candidacies.findById(20L)).thenReturn(Optional.of(candidacy));
    when(candidacies.findByCreatedByUserIdOrderByCreatedAtDesc(7L)).thenReturn(List.of(candidacy));
    when(candidacies.findByElection_CodeOrderByCreatedAtDesc("ELEC-2027")).thenReturn(List.of(candidacy));
    when(candidacies.findAllByOrderByCreatedAtDesc()).thenReturn(List.of(candidacy));
    when(candidacies.existsActiveCandidate(1L, "1234567890123", PoliticalState.RECHAZADO, null))
        .thenReturn(true);
    when(candidacies.existsActiveOffice(1L, 10L, PublicOffice.PRESIDENCIA, null,
        PoliticalState.RECHAZADO, null)).thenReturn(true);
    when(candidacies.hasApprovedOffice(1L, PublicOffice.PRESIDENCIA, null, PoliticalState.APROBADO))
        .thenReturn(false);
    when(candidacies.hasActiveOffice(1L, PublicOffice.PRESIDENCIA, null, PoliticalState.RECHAZADO))
        .thenReturn(true);
    when(candidacies.existsByElection_IdAndPublicOfficeAndState(1L, PublicOffice.PRESIDENCIA,
        PoliticalState.APROBADO)).thenReturn(true);

    assertEquals(20L, adapter.findCandidacyById(20L).orElseThrow().id());
    assertEquals(1, adapter.findCandidaciesByOwner(7L).size());
    assertEquals(1, adapter.findCandidaciesByElectionCode("ELEC-2027").size());
    assertEquals(1, adapter.findAllCandidacies().size());
    assertTrue(adapter.existsActiveCandidate(1L, "1234567890123", null));
    assertTrue(adapter.existsActiveOffice(1L, 10L, PublicOffice.PRESIDENCIA, null, null));
    assertFalse(adapter.hasApprovedOffice(1L, PublicOffice.PRESIDENCIA, null));
    assertTrue(adapter.hasActiveOffice(1L, PublicOffice.PRESIDENCIA, null));
    assertTrue(adapter.hasApprovedPresidency(1L));
  }

  @Test
  void savesCandidacyAndReportsMissingElectionPartyOrCandidacy() {
    when(elections.findById(1L)).thenReturn(Optional.of(election));
    when(parties.findById(10L)).thenReturn(Optional.of(party));
    when(candidacies.findById(20L)).thenReturn(Optional.of(candidacy));
    when(candidacies.save(any(CandidacyEntity.class))).thenAnswer(invocation -> {
      CandidacyEntity saved = invocation.getArgument(0);
      saved.setId(20L);
      return saved;
    });

    assertEquals("1234567890123", adapter.saveCandidacy(candidacyData(null)).candidateCui());
    assertEquals(20L, adapter.saveCandidacy(candidacyData(20L)).id());

    when(elections.findById(2L)).thenReturn(Optional.empty());
    assertThrows(ElectionNotFoundException.class,
        () -> adapter.saveCandidacy(candidacyDataForElection(2L)));
    when(parties.findById(99L)).thenReturn(Optional.empty());
    assertThrows(ElectionNotFoundException.class,
        () -> adapter.saveCandidacy(candidacyDataForParty(99L)));
    when(candidacies.findById(99L)).thenReturn(Optional.empty());
    assertThrows(ElectionNotFoundException.class, () -> adapter.saveCandidacy(candidacyData(99L)));
  }

  @Test
  void savesReviewHistoryWithPartyOrCandidacyAndAllowsNeitherRelation() {
    ReviewHistoryEntity savedPartyReview = reviewEntity(51L, party, null);
    ReviewHistoryEntity savedCandidateReview = reviewEntity(52L, null, candidacy);
    ReviewHistoryEntity savedUnlinkedReview = reviewEntity(53L, null, null);
    when(parties.findById(10L)).thenReturn(Optional.of(party));
    when(candidacies.findById(20L)).thenReturn(Optional.of(candidacy));
    when(reviews.save(any(ReviewHistoryEntity.class))).thenReturn(
        savedPartyReview, savedCandidateReview, savedUnlinkedReview);
    when(reviews.findByPoliticalParty_IdOrderByReviewedAtAsc(10L)).thenReturn(List.of(savedPartyReview));
    when(reviews.findByCandidacy_IdOrderByReviewedAtAsc(20L)).thenReturn(List.of(savedCandidateReview));

    ReviewHistoryData partyResult = adapter.saveReviewHistory(reviewData(10L, null));
    ReviewHistoryData candidacyResult = adapter.saveReviewHistory(reviewData(null, 20L));
    ReviewHistoryData unlinkedResult = adapter.saveReviewHistory(reviewData(null, null));
    assertEquals(10L, partyResult.partyId());
    assertEquals(20L, candidacyResult.candidacyId());
    assertEquals(null, unlinkedResult.partyId());
    assertEquals(1, adapter.findReviewHistoryByPartyId(10L).size());
    assertEquals(1, adapter.findReviewHistoryByCandidacyId(20L).size());

    when(parties.findById(99L)).thenReturn(Optional.empty());
    assertThrows(ElectionNotFoundException.class, () -> adapter.saveReviewHistory(reviewData(99L, null)));
    when(candidacies.findById(99L)).thenReturn(Optional.empty());
    assertThrows(ElectionNotFoundException.class, () -> adapter.saveReviewHistory(reviewData(null, 99L)));
  }

  @Test
  void findsStationsForwardsQueriesAndChecksTableCoverage() {
    when(stations.findById(30L)).thenReturn(Optional.of(station));
    when(stations.findByElection_CodeOrderByCodeAsc("ELEC-2027")).thenReturn(List.of(station));
    when(stations.findByElection_IdOrderByCodeAsc(1L)).thenReturn(List.of(station));
    when(stations.existsByElectionAndCode(1L, "CENTRO-01", null)).thenReturn(true);
    when(stations.existsByElection_IdAndMunicipalityCode(1L, "0101")).thenReturn(true);
    when(stations.existsOtherByMunicipality(1L, "0101", 30L)).thenReturn(false);
    when(tables.existsByPollingStation_Id(30L)).thenReturn(true);

    assertEquals("CENTRO-01", adapter.findStationById(30L).orElseThrow().code());
    assertEquals(1, adapter.findStationsByElectionCode("ELEC-2027").size());
    assertEquals(1, adapter.findStationsByElectionId(1L).size());
    assertTrue(adapter.existsByElectionAndCode(1L, "CENTRO-01", null));
    assertTrue(adapter.hasStationForMunicipality(1L, "0101"));
    assertFalse(adapter.hasOtherStationForMunicipality(1L, "0101", 30L));
    assertTrue(adapter.hasAnyStation(1L));
    assertTrue(adapter.everyStationHasTable(1L));

    when(stations.findByElection_IdOrderByCodeAsc(2L)).thenReturn(List.of());
    assertFalse(adapter.hasAnyStation(2L));
    assertFalse(adapter.everyStationHasTable(2L));
  }

  @Test
  void savesAndDeletesStationAndRequiresElection() {
    when(elections.findById(1L)).thenReturn(Optional.of(election));
    when(stations.findById(30L)).thenReturn(Optional.of(station));
    when(stations.save(any(PollingStationEntity.class))).thenAnswer(invocation -> {
      PollingStationEntity saved = invocation.getArgument(0);
      saved.setId(30L);
      return saved;
    });

    assertEquals("CENTRO-01", adapter.saveStation(stationData(null)).code());
    assertEquals(30L, adapter.saveStation(stationData(30L)).id());
    adapter.deleteStationById(30L);
    verify(stations).deleteById(30L);

    when(elections.findById(2L)).thenReturn(Optional.empty());
    assertThrows(ElectionNotFoundException.class, () -> adapter.saveStation(stationDataForElection(2L)));
    when(stations.findById(99L)).thenReturn(Optional.empty());
    assertThrows(ElectionNotFoundException.class, () -> adapter.saveStation(stationData(99L)));
  }

  @Test
  void findsAndSavesElectoralTablesAndForwardsChecks() {
    when(tables.findById(40L)).thenReturn(Optional.of(table));
    when(tables.findByPollingStation_IdOrderByCodeAsc(30L)).thenReturn(List.of(table));
    when(tables.existsByStationAndCode(30L, "MESA-01", null)).thenReturn(true);
    when(tables.existsByPollingStation_Id(30L)).thenReturn(true);
    when(stations.findById(30L)).thenReturn(Optional.of(station));
    when(tables.save(any(ElectoralTableEntity.class))).thenAnswer(invocation -> {
      ElectoralTableEntity saved = invocation.getArgument(0);
      saved.setId(40L);
      return saved;
    });

    assertEquals("MESA-01", adapter.findTableById(40L).orElseThrow().code());
    assertEquals(1, adapter.findTablesByStationId(30L).size());
    assertTrue(adapter.existsByStationAndCode(30L, "MESA-01", null));
    assertTrue(adapter.hasTables(30L));
    assertEquals(400, adapter.saveTable(tableData(null)).capacity());
    when(tables.findById(40L)).thenReturn(Optional.of(table));
    assertEquals(40L, adapter.saveTable(tableData(40L)).id());
    adapter.deleteTableById(40L);
    verify(tables).deleteById(40L);

    when(stations.findById(99L)).thenReturn(Optional.empty());
    assertThrows(ElectionNotFoundException.class, () -> adapter.saveTable(tableDataForStation(99L)));
    when(tables.findById(99L)).thenReturn(Optional.empty());
    assertThrows(ElectionNotFoundException.class, () -> adapter.saveTable(tableData(99L)));
  }

  private ElectionEntity electionEntity(Long id) {
    ElectionEntity entity = new ElectionEntity();
    entity.setId(id);
    entity.setCode("ELEC-2027");
    entity.setName("Elecciones 2027");
    entity.setPartyRegistrationDeadline(NOW.plusDays(1));
    entity.setCandidacyRegistrationDeadline(NOW.plusDays(2));
    entity.setVoterRegistrationDeadline(NOW.plusDays(3));
    entity.setStartDate(NOW.plusDays(4));
    entity.setEndDate(NOW.plusDays(5));
    entity.setCreatedAt(NOW);
    entity.setState(ElectionState.CONFIGURACION);
    return entity;
  }

  private PoliticalPartyEntity partyEntity(Long id, ElectionEntity parentElection) {
    PoliticalPartyEntity entity = new PoliticalPartyEntity();
    entity.setId(id);
    entity.setElection(parentElection);
    entity.setCode("PAR-001");
    entity.setCreatedByUserId(7L);
    entity.setName("Partido Uno");
    entity.setAcronym("P1");
    entity.setLogoFileId("logo-1");
    entity.setDocumentationFileId("document-1");
    entity.setPhone("55551234");
    entity.setState(PoliticalState.PENDIENTE);
    entity.setCreatedAt(NOW);
    return entity;
  }

  private CandidacyEntity candidacyEntity(Long id, ElectionEntity parentElection,
      PoliticalPartyEntity parentParty) {
    CandidacyEntity entity = new CandidacyEntity();
    entity.setId(id);
    entity.setElection(parentElection);
    entity.setPoliticalParty(parentParty);
    entity.setCreatedByUserId(7L);
    entity.setCandidateCui("1234567890123");
    entity.setPublicOffice(PublicOffice.PRESIDENCIA);
    entity.setPhotoFileId("photo-1");
    entity.setLegalDocumentFileId("legal-1");
    entity.setState(PoliticalState.PENDIENTE);
    entity.setCreatedAt(NOW);
    return entity;
  }

  private PollingStationEntity stationEntity(Long id, ElectionEntity parentElection) {
    PollingStationEntity entity = new PollingStationEntity();
    entity.setId(id);
    entity.setElection(parentElection);
    entity.setCode("CENTRO-01");
    entity.setName("Centro Central");
    entity.setAddress("Avenida Central");
    entity.setDepartmentCode("01");
    entity.setMunicipalityCode("0101");
    entity.setCreatedAt(NOW);
    return entity;
  }

  private ElectoralTableEntity tableEntity(Long id, PollingStationEntity parentStation) {
    ElectoralTableEntity entity = new ElectoralTableEntity();
    entity.setId(id);
    entity.setPollingStation(parentStation);
    entity.setCode("MESA-01");
    entity.setCapacity(400);
    entity.setCreatedAt(NOW);
    return entity;
  }

  private ElectionData electionData(Long id) {
    return new ElectionData(id, "ELEC-2027", "Elecciones 2027", NOW.plusDays(1), NOW.plusDays(2),
        NOW.plusDays(3), NOW.plusDays(4), NOW.plusDays(5), NOW, null, ElectionState.CONFIGURACION);
  }

  private PartyData partyData(Long id) {
    return partyDataForElection(id, 1L);
  }

  private PartyData partyDataForElection(Long electionId) {
    return partyDataForElection(null, electionId);
  }

  private PartyData partyDataForElection(Long id, Long electionId) {
    return new PartyData(id, electionId, "ELEC-2027", "PAR-001", 7L, "Partido Uno", "P1",
        "logo-1", "document-1", "55551234", PoliticalState.PENDIENTE, NOW, null);
  }

  private CandidacyData candidacyData(Long id) {
    return candidacyData(id, 1L, 10L);
  }

  private CandidacyData candidacyDataForElection(Long electionId) {
    return candidacyData(null, electionId, 10L);
  }

  private CandidacyData candidacyDataForParty(Long partyId) {
    return candidacyData(null, 1L, partyId);
  }

  private CandidacyData candidacyData(Long id, Long electionId, Long partyId) {
    return new CandidacyData(id, electionId, "ELEC-2027", partyId, "PAR-001", 7L,
        "1234567890123", PublicOffice.PRESIDENCIA, null, "photo-1", "legal-1",
        PoliticalState.PENDIENTE, NOW, null);
  }

  private ReviewHistoryEntity reviewEntity(Long id, PoliticalPartyEntity reviewParty,
      CandidacyEntity reviewCandidacy) {
    ReviewHistoryEntity entity = new ReviewHistoryEntity();
    entity.setId(id);
    entity.setPoliticalParty(reviewParty);
    entity.setCandidacy(reviewCandidacy);
    entity.setPreviousState(PoliticalState.PENDIENTE);
    entity.setNewState(PoliticalState.APROBADO);
    entity.setReason("Validado");
    entity.setReviewedByUserId(9L);
    entity.setReviewedAt(NOW);
    return entity;
  }

  private ReviewHistoryData reviewData(Long partyId, Long candidacyId) {
    return new ReviewHistoryData(null, partyId, candidacyId, PoliticalState.PENDIENTE,
        PoliticalState.APROBADO, "Validado", 9L, NOW);
  }

  private PollingStationData stationData(Long id) {
    return stationData(id, 1L);
  }

  private PollingStationData stationDataForElection(Long electionId) {
    return stationData(null, electionId);
  }

  private PollingStationData stationData(Long id, Long electionId) {
    return new PollingStationData(id, electionId, "ELEC-2027", "CENTRO-01", "Centro Central",
        "Avenida Central", "01", "0101", NOW, null);
  }

  private ElectoralTableData tableData(Long id) {
    return tableData(id, 30L);
  }

  private ElectoralTableData tableDataForStation(Long stationId) {
    return tableData(null, stationId);
  }

  private ElectoralTableData tableData(Long id, Long stationId) {
    return new ElectoralTableData(id, stationId, "CENTRO-01", "MESA-01", 400, NOW, null);
  }
}

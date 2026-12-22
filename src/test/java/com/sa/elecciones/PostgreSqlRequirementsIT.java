package com.sa.elecciones;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.sa.elecciones.elections.application.api.IElection;
import com.sa.elecciones.elections.domain.ElectionState;
import com.sa.elecciones.elections.infrastructure.persistence.ElectionEntity;
import com.sa.elecciones.elections.infrastructure.persistence.ElectionRepository;
import com.sa.elecciones.elections.infrastructure.persistence.ElectoralTableEntity;
import com.sa.elecciones.elections.infrastructure.persistence.ElectoralTableRepository;
import com.sa.elecciones.elections.infrastructure.persistence.PoliticalPartyEntity;
import com.sa.elecciones.elections.infrastructure.persistence.PoliticalPartyRepository;
import com.sa.elecciones.elections.infrastructure.persistence.PollingStationEntity;
import com.sa.elecciones.elections.infrastructure.persistence.PollingStationRepository;
import com.sa.elecciones.elections.domain.PoliticalState;
import com.sa.elecciones.elections.domain.PublicOffice;
import com.sa.elecciones.votaciones.application.model.BallotSelectionData;
import com.sa.elecciones.votaciones.application.model.VoterParticipationData;
import com.sa.elecciones.votaciones.feat.castvote.application.port.out.ICastVoteRepository;
import com.sa.elecciones.votaciones.feat.consultparticipation.application.port.out.IConsultParticipationRepository;
import com.sa.elecciones.votaciones.application.model.ParticipationCountData;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
// Perfil fijo: aisla la prueba del SPRING_PROFILES_ACTIVE del .env local.
@ActiveProfiles("default")
@Testcontainers(disabledWithoutDocker = true)
class PostgreSqlRequirementsIT {
  @Container
  private static final PostgreSQLContainer<?> POSTGRES =
      new PostgreSQLContainer<>("postgres:16-alpine");

  @Autowired private JdbcTemplate jdbcTemplate;
  @Autowired private IElection electionPort;
  @Autowired private ElectionRepository electionRepository;
  @Autowired private PollingStationRepository pollingStationRepository;
  @Autowired private ElectoralTableRepository electoralTableRepository;
  @Autowired private PoliticalPartyRepository politicalPartyRepository;
  @Autowired private ICastVoteRepository castVoteRepository;
  @Autowired private IConsultParticipationRepository participationRepository;

  @DynamicPropertySource
  static void databaseProperties(DynamicPropertyRegistry registry) {
    registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
    registry.add("spring.datasource.username", POSTGRES::getUsername);
    registry.add("spring.datasource.password", POSTGRES::getPassword);
    registry.add("storage.provider", () -> "local");
    registry.add("storage.local.directory", () -> "target/test-uploads");
    registry.add("security.jwt.secret-key", () -> "dGVzdC1rZXktbXVzdC1iZS1tb3JlLXRoYW4tMzItYnl0ZXM=");
    registry.add("spring.security.oauth2.client.registration.renap.client-id", () -> "test-client");
    registry.add("spring.security.oauth2.client.registration.renap.client-secret", () -> "test-secret");
    registry.add("territories.sync.initial-delay", () -> "PT1H");
  }

  @Test
  void flywayCreatesTheModuleTables() {
    Integer migrations = jdbcTemplate.queryForObject(
        "SELECT COUNT(*) FROM flyway_schema_history WHERE success = TRUE", Integer.class);
    Integer notificationTable = jdbcTemplate.queryForObject(
        "SELECT COUNT(*) FROM information_schema.tables WHERE table_name = 'notification'", Integer.class);
    Integer usersTable = jdbcTemplate.queryForObject(
        "SELECT COUNT(*) FROM information_schema.tables WHERE table_name = 'users'", Integer.class);

    assertTrue(migrations != null && migrations >= 5);
    assertEquals(1, notificationTable);
    assertEquals(1, usersTable);
    assertEquals(0, jdbcTemplate.queryForObject(
        "SELECT count(*) FROM public.flyway_schema_history WHERE description = 'demo citizen accounts'",
        Integer.class), "Demo data must only be loaded by the demo profile");
  }

  @Test
  void concurrentSeatReservationsCannotConsumeTheSameLastPlace() throws Exception {
    Long tableId = createElectionAndTable(1);
    CountDownLatch ready = new CountDownLatch(2);
    CountDownLatch start = new CountDownLatch(1);
    ExecutorService executor = Executors.newFixedThreadPool(2);
    try {
      Future<Boolean> first = executor.submit(() -> reserveSeat(ready, start, tableId));
      Future<Boolean> second = executor.submit(() -> reserveSeat(ready, start, tableId));
      assertTrue(ready.await(5, TimeUnit.SECONDS));
      start.countDown();

      int successfulReservations = (first.get(10, TimeUnit.SECONDS) ? 1 : 0)
          + (second.get(10, TimeUnit.SECONDS) ? 1 : 0);
      Integer capacity = jdbcTemplate.queryForObject(
          "SELECT capacity FROM elections.electoral_table WHERE id = ?", Integer.class, tableId);

      assertEquals(1, successfulReservations);
      assertEquals(0, capacity);
    } finally {
      executor.shutdownNow();
    }
  }

  @Test
  void concurrentVotesAcceptOneParticipationAndOneAnonymousBallot() throws Exception {
    Long electionId = System.nanoTime();
    CountDownLatch ready = new CountDownLatch(2);
    CountDownLatch start = new CountDownLatch(1);
    ExecutorService executor = Executors.newFixedThreadPool(2);
    try {
      Future<Boolean> first = executor.submit(() -> saveVote(ready, start, electionId));
      Future<Boolean> second = executor.submit(() -> saveVote(ready, start, electionId));
      assertTrue(ready.await(5, TimeUnit.SECONDS));
      start.countDown();

      int acceptedVotes = (first.get(10, TimeUnit.SECONDS) ? 1 : 0)
          + (second.get(10, TimeUnit.SECONDS) ? 1 : 0);
      Integer participationCount = jdbcTemplate.queryForObject(
          "SELECT COUNT(*) FROM votaciones.voter_participation WHERE election_id = ? AND user_id = 7001",
          Integer.class,
          electionId);
      Integer ballotCount = jdbcTemplate.queryForObject(
          "SELECT COUNT(*) FROM votaciones.ballot WHERE election_id = ?", Integer.class, electionId);

      assertEquals(1, acceptedVotes);
      assertEquals(1, participationCount);
      assertEquals(1, ballotCount);
    } finally {
      executor.shutdownNow();
    }
  }

  @Test
  void postgresRejectsDuplicateActivePartyName() {
    ElectionEntity election = createElection();
    politicalPartyRepository.saveAndFlush(party(election, "Party-" + UUID.randomUUID(), "Same Party"));

    org.junit.jupiter.api.Assertions.assertThrows(
        RuntimeException.class,
        () -> politicalPartyRepository.saveAndFlush(
            party(election, "Party-" + UUID.randomUUID(), " same party ")));
  }

  @Test
  void ballotOrderCannotBeMatchedWithParticipationOrder() {
    Long electionId = System.nanoTime();
    int voters = 12;
    for (int voter = 0; voter < voters; voter++) {
      VoterParticipationData participation = new VoterParticipationData(
          electionId, 8000L + voter, 9001L, OffsetDateTime.now(ZoneOffset.UTC));
      castVoteRepository.saveParticipationAndAnonymousBallot(participation, "MUN-1", List.of(
          new BallotSelectionData(PublicOffice.PRESIDENCIA, null, true),
          new BallotSelectionData(PublicOffice.ALCALDIA, null, true)));
    }

    List<Long> participationUsersById = jdbcTemplate.queryForList(
        "SELECT user_id FROM votaciones.voter_participation WHERE election_id = ? ORDER BY id",
        Long.class, electionId);
    List<Long> ballotIdsByCreation = jdbcTemplate.queryForList(
        "SELECT b.id FROM votaciones.ballot b WHERE b.election_id = ? "
            + "ORDER BY (SELECT MIN(s.id) FROM votaciones.ballot_selection s WHERE s.ballot_id = b.id)",
        Long.class, electionId);
    List<Long> ballotIdsSorted = ballotIdsByCreation.stream().sorted().toList();
    Integer distinctCreatedAt = jdbcTemplate.queryForObject(
        "SELECT COUNT(DISTINCT created_at) FROM votaciones.ballot WHERE election_id = ?",
        Integer.class, electionId);

    assertEquals(voters, participationUsersById.size());
    assertEquals(voters, ballotIdsByCreation.size());
    // Participation keeps the voting order; ballot and selection ids must not reproduce it.
    assertTrue(!ballotIdsByCreation.equals(ballotIdsSorted),
        "Ballot ids follow the same order as the voters' participation");
    assertEquals(1, distinctCreatedAt);
  }

  @Test
  void participationCountsAreReadFromTheVotacionesSchema() {
    Long electionId = System.nanoTime();
    jdbcTemplate.update("INSERT INTO votaciones.electoral_registration (election_id, user_id, "
        + "electoral_table_id, department_code, municipality_code, enabled_at_registration, registered_at) "
        + "VALUES (?, 1, 1, 'D1', 'M1', TRUE, now()), (?, 2, 1, 'D1', 'M1', TRUE, now())",
        electionId, electionId);
    castVoteRepository.saveParticipationAndAnonymousBallot(
        new VoterParticipationData(electionId, 1L, 1L, OffsetDateTime.now(ZoneOffset.UTC)), "M1",
        List.of(new BallotSelectionData(PublicOffice.PRESIDENCIA, null, true),
            new BallotSelectionData(PublicOffice.ALCALDIA, null, true)));

    List<ParticipationCountData> counts = participationRepository.findParticipationCounts(electionId);

    assertEquals(1, counts.size());
    assertEquals(2L, counts.get(0).registeredVoters());
    assertEquals(1L, counts.get(0).participants());
  }

  @Test
  void availableTablesForMunicipalityCanBeReadOutsideAnOpenSession() {
    Long tableId = createElectionAndTable(3);
    Long electionId = findElectionIdForTable(tableId);

    // El caso de uso de empadronamiento invoca la API publica sin transaccion propia:
    // el adaptador debe abrir la sesion para resolver el centro (relacion LAZY).
    var tables = electionPort.findTablesByElectionIdAndMunicipalityCode(electionId, "M1");

    assertEquals(1, tables.size());
    assertEquals(tableId, tables.get(0).id());
    assertTrue(tables.get(0).stationCode().startsWith("STA-"),
        "The station code must be resolved from the LAZY polling station");
  }

  private boolean reserveSeat(CountDownLatch ready, CountDownLatch start, Long tableId)
      throws InterruptedException {
    ready.countDown();
    start.await();
    return electionPort.reserveAvailableSeat(findElectionIdForTable(tableId), tableId);
  }

  private Long findElectionIdForTable(Long tableId) {
    return jdbcTemplate.queryForObject(
        "SELECT station.election_id FROM elections.electoral_table table_row "
            + "JOIN elections.polling_station station ON station.id = table_row.polling_station_id "
            + "WHERE table_row.id = ?",
        Long.class,
        tableId);
  }

  private boolean saveVote(CountDownLatch ready, CountDownLatch start, Long electionId)
      throws InterruptedException {
    ready.countDown();
    start.await();
    try {
      VoterParticipationData participation = new VoterParticipationData(
          electionId, 7001L, 9001L, OffsetDateTime.now(ZoneOffset.UTC));
      castVoteRepository.saveParticipationAndAnonymousBallot(participation, "MUN-1", List.of());
      return true;
    } catch (RuntimeException exception) {
      return false;
    }
  }

  private Long createElectionAndTable(int capacity) {
    ElectionEntity election = createElection();
    PollingStationEntity station = new PollingStationEntity();
    station.setElection(election);
    station.setCode("STA-" + UUID.randomUUID().toString().substring(0, 8));
    station.setName("Integration station");
    station.setAddress("Test address");
    station.setDepartmentCode("D1");
    station.setMunicipalityCode("M1");
    station.setCreatedAt(OffsetDateTime.now(ZoneOffset.UTC));
    PollingStationEntity savedStation = pollingStationRepository.saveAndFlush(station);

    ElectoralTableEntity table = new ElectoralTableEntity();
    table.setPollingStation(savedStation);
    table.setCode("TABLE-" + UUID.randomUUID().toString().substring(0, 8));
    table.setCapacity(capacity);
    table.setCreatedAt(OffsetDateTime.now(ZoneOffset.UTC));
    return electoralTableRepository.saveAndFlush(table).getId();
  }

  private ElectionEntity createElection() {
    OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
    ElectionEntity election = new ElectionEntity();
    election.setCode("IT-" + UUID.randomUUID());
    election.setName("Integration election");
    election.setPartyRegistrationDeadline(now.plusDays(1));
    election.setCandidacyRegistrationDeadline(now.plusDays(2));
    election.setVoterRegistrationDeadline(now.plusDays(3));
    election.setStartDate(now.plusDays(4));
    election.setEndDate(now.plusDays(4).plusHours(12));
    election.setState(ElectionState.PUBLICADA);
    election.setCreatedAt(now);
    return electionRepository.saveAndFlush(election);
  }

  private PoliticalPartyEntity party(ElectionEntity election, String code, String name) {
    PoliticalPartyEntity party = new PoliticalPartyEntity();
    party.setElection(election);
    party.setCode(code);
    party.setCreatedByUserId(1L);
    party.setName(name);
    party.setAcronym("A" + UUID.randomUUID().toString().substring(0, 4));
    party.setLogoFileId("public/logo.png");
    party.setDocumentationFileId("private/doc.pdf");
    party.setPhone("12345678");
    party.setState(PoliticalState.PENDIENTE);
    party.setCreatedAt(OffsetDateTime.now(ZoneOffset.UTC));
    return party;
  }
}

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
import com.sa.elecciones.votaciones.application.model.VoterParticipationData;
import com.sa.elecciones.votaciones.feat.castvote.application.port.out.ICastVoteRepository;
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
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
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
          "SELECT capacity FROM electoral_table WHERE id = ?", Integer.class, tableId);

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
          "SELECT COUNT(*) FROM voter_participation WHERE election_id = ? AND user_id = 7001",
          Integer.class,
          electionId);
      Integer ballotCount = jdbcTemplate.queryForObject(
          "SELECT COUNT(*) FROM ballot WHERE election_id = ?", Integer.class, electionId);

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

  private boolean reserveSeat(CountDownLatch ready, CountDownLatch start, Long tableId)
      throws InterruptedException {
    ready.countDown();
    start.await();
    return electionPort.reserveAvailableSeat(findElectionIdForTable(tableId), tableId);
  }

  private Long findElectionIdForTable(Long tableId) {
    return jdbcTemplate.queryForObject(
        "SELECT station.election_id FROM electoral_table table_row "
            + "JOIN polling_station station ON station.id = table_row.polling_station_id "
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

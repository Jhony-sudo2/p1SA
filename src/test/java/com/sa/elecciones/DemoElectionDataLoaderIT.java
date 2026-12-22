package com.sa.elecciones;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.sa.elecciones.shared.configs.DemoElectionDataLoader;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

/** El perfil demo deja cargados al arrancar los datos ficticios minimos del enunciado. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc
@ActiveProfiles("demo")
@Testcontainers(disabledWithoutDocker = true)
class DemoElectionDataLoaderIT {
  private static final String CONTEXT = "/api";

  @Container
  private static final PostgreSQLContainer<?> POSTGRES =
      new PostgreSQLContainer<>("postgres:16-alpine");

  @Autowired private JdbcTemplate jdbcTemplate;
  @Autowired private MockMvc mockMvc;
  @Autowired private DemoElectionDataLoader loader;

  @DynamicPropertySource
  static void properties(DynamicPropertyRegistry registry) {
    registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
    registry.add("spring.datasource.username", POSTGRES::getUsername);
    registry.add("spring.datasource.password", POSTGRES::getPassword);
    registry.add("storage.provider", () -> "local");
    registry.add("storage.local.directory", () -> "target/test-uploads");
    registry.add("security.jwt.secret-key", () -> "dGVzdC1rZXktbXVzdC1iZS1tb3JlLXRoYW4tMzItYnl0ZXM=");
    registry.add("spring.security.oauth2.client.registration.renap.client-id", () -> "test-client");
    registry.add("spring.security.oauth2.client.registration.renap.client-secret", () -> "test-secret");
    registry.add("territories.sync.initial-delay", () -> "PT1H");
    registry.add("app.bootstrap.enabled", () -> "true");
    seedUser(registry, 0, "ADMIN", "9000000000001", "admin.it@example.org");
    seedUser(registry, 1, "REVIEWER", "9000000000002", "revisor1.it@example.org");
    seedUser(registry, 2, "REVIEWER", "9000000000003", "revisor2.it@example.org");
  }

  private static void seedUser(DynamicPropertyRegistry registry, int index, String role, String cui, String email) {
    String prefix = "app.bootstrap.users[" + index + "].";
    registry.add(prefix + "role", () -> role);
    registry.add(prefix + "cui", () -> cui);
    registry.add(prefix + "email", () -> email);
    registry.add(prefix + "password", () -> "clave-de-prueba-it");
    registry.add(prefix + "name", () -> "Cuenta");
    registry.add(prefix + "last-name", () -> "Prueba");
    registry.add(prefix + "birth-date", () -> "1980-01-01");
  }

  @Test
  void loadsTheMinimumFictitiousDataOfTheAssignment() {
    assertEquals(1, count("SELECT count(*) FROM elections.elections "
        + "WHERE code = 'ELEC-CARGA-2027' AND state = 'PUBLICADA'"));
    assertEquals(3, count("SELECT count(*) FROM elections.political_party WHERE state = 'APROBADO'"));
    assertAtLeast(2, "SELECT count(DISTINCT department_code) FROM elections.polling_station");
    assertAtLeast(3, "SELECT count(DISTINCT municipality_code) FROM elections.polling_station");
    assertAtLeast(6, "SELECT count(*) FROM elections.polling_station");
    assertAtLeast(12, "SELECT count(*) FROM elections.electoral_table");
    assertAtLeast(50, "SELECT count(*) FROM users.users WHERE role = 'USER'");
    assertEquals(50, count("SELECT count(*) FROM votaciones.electoral_registration"));
    assertEquals(30, count("SELECT count(*) FROM votaciones.ballot"));
    assertEquals(30, count("SELECT count(*) FROM votaciones.voter_participation"));
    assertEquals(0, count("SELECT count(*) FROM elections.electoral_table WHERE capacity < 0"));
  }

  @Test
  void publishedResultsAndParticipationAreServedByTheApi() throws Exception {
    long electionId = count("SELECT id FROM elections.elections WHERE code = 'ELEC-CARGA-2027'");
    mockMvc.perform(api(get(CONTEXT + "/v1/elections/" + electionId + "/results/final")
            .param("scope", "NACIONAL").param("scopeCode", "NACIONAL")))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.offices[0].totalVotes").value(30))
        .andExpect(jsonPath("$.offices[0].blankVotes").value(3));
    mockMvc.perform(api(get(CONTEXT + "/v1/elections/" + electionId + "/participation")))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.metrics[0].registeredVoters").value(50))
        .andExpect(jsonPath("$.metrics[0].participants").value(30));
  }

  @Test
  void approvedLogosAreStoredAsPublicFiles() throws Exception {
    String logo = jdbcTemplate.queryForObject("SELECT min(logo_file_id) FROM elections.political_party "
        + "WHERE state = 'APROBADO'", String.class);
    mockMvc.perform(api(get(CONTEXT + "/files").param("fileId", logo)))
        .andExpect(status().isOk());
  }

  @Test
  void loadingAgainDoesNotDuplicateTheElection() {
    loader.load();
    assertEquals(1, count("SELECT count(*) FROM elections.elections WHERE code = 'ELEC-CARGA-2027'"));
    assertEquals(30, count("SELECT count(*) FROM votaciones.ballot"));
  }

  private MockHttpServletRequestBuilder api(MockHttpServletRequestBuilder builder) {
    return builder.contextPath(CONTEXT);
  }

  private void assertAtLeast(long minimum, String sql) {
    long actual = count(sql);
    if (actual < minimum) {
      throw new AssertionError(sql + " devolvio " + actual + ", se esperaba al menos " + minimum);
    }
  }

  private long count(String sql) {
    return jdbcTemplate.queryForObject(sql, Long.class);
  }
}

package com.sa.elecciones;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

/** El perfil demo precarga las cuentas de ciudadanos mediante una migracion Flyway exclusiva. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@ActiveProfiles("demo")
@Testcontainers(disabledWithoutDocker = true)
class DemoProfileMigrationIT {
  private static final int DEMO_CITIZENS = 51;

  @Container
  private static final PostgreSQLContainer<?> POSTGRES =
      new PostgreSQLContainer<>("postgres:16-alpine");

  @Autowired private JdbcTemplate jdbcTemplate;
  @Autowired private PasswordEncoder passwordEncoder;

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
    // Aisla la prueba del .env local: solo deben existir las cuentas de la migracion demo.
    registry.add("app.bootstrap.enabled", () -> "false");
    registry.add("spring.flyway.placeholders.demo_email_local", () -> "prueba.it");
    registry.add("spring.flyway.placeholders.demo_email_domain", () -> "example.org");
  }

  @Test
  void demoProfileLoadsActiveCitizenAccountsOnly() {
    assertEquals(DEMO_CITIZENS, count("SELECT count(*) FROM users.users WHERE role = 'USER' AND is_active"));
    assertEquals(0, count("SELECT count(*) FROM users.users WHERE role <> 'USER'"));
    assertEquals(0, count("SELECT count(*) FROM elections.elections"));
    assertEquals(0, count("SELECT count(*) FROM votaciones.electoral_registration"));
    assertEquals(1, count("SELECT count(*) FROM public.flyway_schema_history "
        + "WHERE description = 'demo citizen accounts' AND success"));
  }

  @Test
  void demoAccountsUseThePlaceholderEmailAndTheDocumentedPassword() {
    List<String> emails = jdbcTemplate.queryForList("SELECT email FROM users.users ORDER BY email", String.class);
    assertTrue(emails.stream().allMatch(email -> email.matches("prueba\\.it\\+\\d{2}@example\\.org")), emails::toString);
    List<String> hashes = jdbcTemplate.queryForList("SELECT DISTINCT password FROM users.users", String.class);
    assertEquals(1, hashes.size());
    assertTrue(passwordEncoder.matches("hola123456", hashes.get(0)));
  }

  @Test
  void demoMigrationIsIdempotent() {
    String script = new String(readScript(), java.nio.charset.StandardCharsets.UTF_8)
        .replace("${demo_email_local}", "prueba.it")
        .replace("${demo_email_domain}", "example.org");
    jdbcTemplate.execute(script);
    assertEquals(DEMO_CITIZENS, count("SELECT count(*) FROM users.users"));
  }

  private byte[] readScript() {
    try (var in = getClass().getResourceAsStream("/db/demo/R__demo_citizen_accounts.sql")) {
      return in.readAllBytes();
    } catch (java.io.IOException exception) {
      throw new IllegalStateException(exception);
    }
  }

  private long count(String sql) {
    return jdbcTemplate.queryForObject(sql, Long.class);
  }
}

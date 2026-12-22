package com.sa.elecciones;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.sa.elecciones.users.application.model.AuthenticatedUser;
import com.sa.elecciones.users.application.port.out.ITokenIssuer;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

/** Pruebas de API (MockMvc): autenticacion 401, autorizacion 403, validaciones y Problem Details. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
// Perfil fijo: aisla la prueba del SPRING_PROFILES_ACTIVE del .env local.
@ActiveProfiles("default")
@AutoConfigureMockMvc
@Testcontainers(disabledWithoutDocker = true)
class ApiSecurityAndValidationIT {
  private static final String CONTEXT = "/api";

  @Container
  private static final PostgreSQLContainer<?> POSTGRES =
      new PostgreSQLContainer<>("postgres:16-alpine");

  @Autowired private MockMvc mockMvc;
  @Autowired private ITokenIssuer tokenIssuer;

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
  void privateEndpointWithoutTokenReturns401ProblemDetails() throws Exception {
    mockMvc.perform(api(get(CONTEXT + "/v1/users/profile")))
        .andExpect(status().isUnauthorized())
        .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
        .andExpect(jsonPath("$.status").value(401))
        .andExpect(jsonPath("$.instance").value(CONTEXT + "/v1/users/profile"));
  }

  @Test
  void invalidTokenReturns401() throws Exception {
    mockMvc.perform(api(get(CONTEXT + "/v1/parties/mine"))
            .header(HttpHeaders.AUTHORIZATION, "Bearer not-a-valid-jwt"))
        .andExpect(status().isUnauthorized())
        .andExpect(jsonPath("$.status").value(401));
  }

  @Test
  void citizenCannotCreateElections() throws Exception {
    mockMvc.perform(api(post(CONTEXT + "/v1/elections"))
            .header(HttpHeaders.AUTHORIZATION, bearer("ROLE_USER"))
            .contentType(MediaType.APPLICATION_JSON)
            .content(validElectionJson()))
        .andExpect(status().isForbidden())
        .andExpect(jsonPath("$.status").value(403));
  }

  @Test
  void citizenCannotChangeElectionState() throws Exception {
    mockMvc.perform(api(patch(CONTEXT + "/v1/elections/ELEC-X/state"))
            .header(HttpHeaders.AUTHORIZATION, bearer("ROLE_USER"))
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"evaluationDate\":\"2027-06-01T06:00:00-06:00\"}"))
        .andExpect(status().isForbidden());
  }

  @Test
  void citizenCannotReviewPartyRequests() throws Exception {
    mockMvc.perform(api(post(CONTEXT + "/v1/parties/1/review"))
            .header(HttpHeaders.AUTHORIZATION, bearer("ROLE_USER"))
            .param("decision", "APROBAR")
            .param("evaluationDate", "2027-01-10T13:00:00-06:00"))
        .andExpect(status().isForbidden());
  }

  @Test
  void reviewerCannotRegisterAPartyBecauseOnlyCitizensRepresentParties() throws Exception {
    mockMvc.perform(multipart(CONTEXT + "/v1/elections/ELEC-X/parties")
                .contextPath(CONTEXT)
                .file(new MockMultipartFile("logo", "logo.png", "image/png", new byte[] {1}))
                .file(new MockMultipartFile("documentation", "doc.pdf", "application/pdf", new byte[] {1}))
                .param("name", "Partido")
                .param("acronym", "PT")
                .param("phone", "12345678")
                .param("evaluationDate", "2027-01-10T12:00:00-06:00")
                .header(HttpHeaders.AUTHORIZATION, bearer("ROLE_REVIEWER")))
        .andExpect(status().isForbidden());
  }

  @Test
  void citizenCannotQueryNotificationLogOrElectoralRoll() throws Exception {
    mockMvc.perform(api(get(CONTEXT + "/v1/notifications"))
            .header(HttpHeaders.AUTHORIZATION, bearer("ROLE_USER")))
        .andExpect(status().isForbidden());
    mockMvc.perform(api(get(CONTEXT + "/v1/elections/1/electoral-roll"))
            .header(HttpHeaders.AUTHORIZATION, bearer("ROLE_REVIEWER")))
        .andExpect(status().isForbidden());
  }

  @Test
  void adminRequestWithMissingFieldsReturns400ProblemDetails() throws Exception {
    mockMvc.perform(api(post(CONTEXT + "/v1/elections"))
            .header(HttpHeaders.AUTHORIZATION, bearer("ROLE_ADMIN"))
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"code\":\"\",\"name\":\"Sin fechas\"}"))
        .andExpect(status().isBadRequest())
        .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
        .andExpect(jsonPath("$.status").value(400));
  }

  @Test
  void citizenSelfRegistrationValidatesRequiredFields() throws Exception {
    mockMvc.perform(api(post(CONTEXT + "/v1/users"))
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"cui\":\"\",\"email\":\"\",\"password\":\"\"}"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.status").value(400));
  }

  @Test
  void publicParticipationQueryDoesNotRequireAuthentication() throws Exception {
    mockMvc.perform(api(get(CONTEXT + "/v1/elections/999999/participation")))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.status").value(404));
  }

  private MockHttpServletRequestBuilder api(MockHttpServletRequestBuilder builder) {
    return builder.contextPath(CONTEXT);
  }

  private String bearer(String role) {
    AuthenticatedUser user = new AuthenticatedUser(4242L, "9999999999999", "api-test@example.com",
        "Api", "Test", List.of(role));
    return "Bearer " + tokenIssuer.issue(user).value();
  }

  private String validElectionJson() {
    return "{\"code\":\"API-1\",\"name\":\"Api\","
        + "\"partyRegistrationDeadline\":\"2027-01-15T23:59:00-06:00\","
        + "\"candidacyRegistrationDeadline\":\"2027-02-15T23:59:00-06:00\","
        + "\"voterRegistrationDeadline\":\"2027-03-15T23:59:00-06:00\","
        + "\"startDate\":\"2027-06-01T06:00:00-06:00\","
        + "\"endDate\":\"2027-06-01T18:00:00-06:00\","
        + "\"evaluationDate\":\"2026-12-01T12:00:00-06:00\"}";
  }
}

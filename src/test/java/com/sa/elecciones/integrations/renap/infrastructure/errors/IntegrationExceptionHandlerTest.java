package com.sa.elecciones.integrations.renap.infrastructure.errors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.sa.elecciones.integrations.renap.api.IntegrationException;
import com.sa.elecciones.integrations.renap.api.IntegrationException.FailureType;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;

class IntegrationExceptionHandlerTest {
  private final IntegrationExceptionHandler handler = new IntegrationExceptionHandler();
  private HttpServletRequest request;

  @BeforeEach
  void setUp() {
    request = mock(HttpServletRequest.class);
    when(request.getRequestURI()).thenReturn("/api/v1/users");
  }

  @Test
  void renapRateLimitIsReportedAsTemporaryUnavailabilityWithRetryAfter() {
    ResponseEntity<ProblemDetail> response = handle(FailureType.UPSTREAM_RESPONSE, 429, "5");

    assertEquals(503, response.getStatusCode().value());
    assertEquals("5", response.getHeaders().getFirst(HttpHeaders.RETRY_AFTER));
    assertEquals(429, response.getBody().getProperties().get("upstreamStatus"));
    assertEquals("The RENAP service is temporarily unavailable", response.getBody().getDetail());
  }

  @Test
  void renapUnavailableKeepsRetryAfter() {
    ResponseEntity<ProblemDetail> response = handle(FailureType.UPSTREAM_RESPONSE, 503, "10");

    assertEquals(503, response.getStatusCode().value());
    assertEquals("10", response.getHeaders().getFirst(HttpHeaders.RETRY_AFTER));
  }

  @Test
  void renapTimeoutsMapToGatewayTimeout() {
    assertEquals(504, handle(FailureType.TIMEOUT, null, null).getStatusCode().value());
    assertEquals(504, handle(FailureType.UPSTREAM_RESPONSE, 504, null).getStatusCode().value());
    assertEquals(504, handle(FailureType.UPSTREAM_RESPONSE, 408, null).getStatusCode().value());
  }

  @Test
  void otherRenapFailuresMapToBadGatewayOrUnavailable() {
    ResponseEntity<ProblemDetail> serverError = handle(FailureType.UPSTREAM_RESPONSE, 500, "7");
    assertEquals(502, serverError.getStatusCode().value());
    assertNull(serverError.getHeaders().getFirst(HttpHeaders.RETRY_AFTER));
    assertEquals(502, handle(FailureType.UPSTREAM_RESPONSE, null, null).getStatusCode().value());
    assertEquals(503, handle(FailureType.CONNECTION_FAILURE, null, null).getStatusCode().value());
  }

  private ResponseEntity<ProblemDetail> handle(FailureType type, Integer upstream, String retryAfter) {
    return handler.handle(new IntegrationException("RENAP failure", null, type, upstream, retryAfter), request);
  }
}

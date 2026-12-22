package com.sa.elecciones.integrations.renap.infrastructure.errors;

import com.sa.elecciones.integrations.renap.api.IntegrationException;
import jakarta.servlet.http.HttpServletRequest;
import java.net.URI;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class IntegrationExceptionHandler {
  private static final Logger LOGGER = LoggerFactory.getLogger(IntegrationExceptionHandler.class);
  private static final URI PROBLEM_TYPE = URI.create("urn:problem:integration-failure");

  @ExceptionHandler(IntegrationException.class)
  public ResponseEntity<ProblemDetail> handle(
      IntegrationException exception, HttpServletRequest request) {
    HttpStatus status = integrationStatus(exception);
    ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, integrationDetail(status));
    problem.setType(PROBLEM_TYPE);
    problem.setTitle("Integration failure");
    problem.setInstance(URI.create(request.getRequestURI()));
    problem.setProperty("integration", "RENAP");
    if (exception.upstreamStatusCode() != null) {
      problem.setProperty("upstreamStatus", exception.upstreamStatusCode());
    }

    // Sin la traza: el mensaje de la causa incluye la URL consultada (/citizens/{cui}) y el cuerpo
    // de RENAP, y el CUI es un dato personal que no debe quedar en los logs.
    LOGGER.warn("RENAP integration failure type={} upstreamStatus={} cause={}",
        exception.failureType(), exception.upstreamStatusCode(),
        exception.getCause() == null ? "none" : exception.getCause().getClass().getSimpleName());

    ResponseEntity.BodyBuilder response = ResponseEntity.status(status);
    if (status == HttpStatus.SERVICE_UNAVAILABLE
        && exception.retryAfter() != null
        && !exception.retryAfter().isBlank()) {
      response.header(HttpHeaders.RETRY_AFTER, exception.retryAfter());
    }
    return response.body(problem);
  }

  private HttpStatus integrationStatus(IntegrationException exception) {
    return switch (exception.failureType()) {
      case TIMEOUT -> HttpStatus.GATEWAY_TIMEOUT;
      case CONNECTION_FAILURE -> HttpStatus.SERVICE_UNAVAILABLE;
      case UPSTREAM_RESPONSE -> upstreamStatus(exception.upstreamStatusCode());
    };
  }

  private HttpStatus upstreamStatus(Integer upstreamStatusCode) {
    if (upstreamStatusCode == null) {
      return HttpStatus.BAD_GATEWAY;
    }
    // 429: RENAP limita la frecuencia de consultas; es una indisponibilidad temporal y el
    // cliente debe reintentar (se propaga Retry-After), no un error de la respuesta de RENAP.
    if (upstreamStatusCode == HttpStatus.SERVICE_UNAVAILABLE.value()
        || upstreamStatusCode == HttpStatus.TOO_MANY_REQUESTS.value()) {
      return HttpStatus.SERVICE_UNAVAILABLE;
    }
    if (upstreamStatusCode == HttpStatus.GATEWAY_TIMEOUT.value()
        || upstreamStatusCode == HttpStatus.REQUEST_TIMEOUT.value()) {
      return HttpStatus.GATEWAY_TIMEOUT;
    }
    return HttpStatus.BAD_GATEWAY;
  }

  private String integrationDetail(HttpStatus status) {
    return switch (status) {
      case SERVICE_UNAVAILABLE -> "The RENAP service is temporarily unavailable";
      case GATEWAY_TIMEOUT -> "RENAP did not respond within the configured time limit";
      default -> "RENAP returned an error while processing the request";
    };
  }
}

package com.sa.elecciones.elections.infrastructure.errors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.sa.elecciones.elections.application.exception.ElectionConflictException;
import com.sa.elecciones.elections.application.exception.ElectionForbiddenException;
import com.sa.elecciones.elections.application.exception.ElectionNotFoundException;
import com.sa.elecciones.elections.application.exception.FileStorageUnavailableException;
import com.sa.elecciones.elections.application.exception.ResultsModuleUnavailableException;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.orm.ObjectOptimisticLockingFailureException;

class ElectionExceptionHandlerTest {
  private final ElectionExceptionHandler handler = new ElectionExceptionHandler();
  private HttpServletRequest request;

  @BeforeEach
  void setUp() {
    request = mock(HttpServletRequest.class);
    when(request.getRequestURI()).thenReturn("/api/elections/2027");
  }

  @Test
  void mapsMissingAndForbiddenElectionErrors() {
    assertProblem(handler.notFound(new ElectionNotFoundException("Election missing"), request),
        HttpStatus.NOT_FOUND, "Election missing");
    assertProblem(handler.forbidden(new ElectionForbiddenException("Not owner"), request),
        HttpStatus.FORBIDDEN, "Not owner");
  }

  @Test
  void mapsDomainAndPersistenceConflicts() {
    assertProblem(handler.conflict(new ElectionConflictException("Election is closed"), request),
        HttpStatus.CONFLICT, "Election is closed");
    assertProblem(handler.conflict(new DataIntegrityViolationException("duplicate"), request),
        HttpStatus.CONFLICT, "The request conflicts with current election data");
    ObjectOptimisticLockingFailureException optimisticFailure =
        mock(ObjectOptimisticLockingFailureException.class);
    assertProblem(handler.conflict(optimisticFailure, request), HttpStatus.CONFLICT,
        "The request conflicts with current election data");
  }

  @Test
  void mapsUnavailableStorageAndResultsServices() {
    assertProblem(handler.unavailable(new FileStorageUnavailableException("Storage unavailable"), request),
        HttpStatus.SERVICE_UNAVAILABLE, "Storage unavailable");
    assertProblem(handler.unavailable(new ResultsModuleUnavailableException("Results unavailable"), request),
        HttpStatus.SERVICE_UNAVAILABLE, "Results unavailable");
  }

  private void assertProblem(ResponseEntity<ProblemDetail> response, HttpStatus status,
      String detail) {
    assertEquals(status, response.getStatusCode());
    assertEquals(detail, response.getBody().getDetail());
    assertEquals(status.getReasonPhrase(), response.getBody().getTitle());
    assertEquals("/api/elections/2027", response.getBody().getInstance().toString());
  }
}

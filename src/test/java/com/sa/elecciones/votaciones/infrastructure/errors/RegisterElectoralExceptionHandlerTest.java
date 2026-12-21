package com.sa.elecciones.votaciones.infrastructure.errors;

import static com.sa.elecciones.votaciones.VotacionesTestFixtures.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.sa.elecciones.votaciones.application.api.ElectoralTableCapacityUnavailableException;
import com.sa.elecciones.votaciones.feat.registerelectoral.application.error.AlreadyRegisteredForElectionException;
import com.sa.elecciones.votaciones.feat.registerelectoral.application.error.CitizenNotFoundForRegistrationException;
import com.sa.elecciones.votaciones.feat.registerelectoral.application.error.ElectionNotFoundForRegistrationException;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;

class RegisterElectoralExceptionHandlerTest {
  private final RegisterElectoralExceptionHandler handler = new RegisterElectoralExceptionHandler();

  @Test
  void returnsProblemDetailsForNotFoundAndEligibilityErrors() {
    HttpServletRequest request = request();

    ResponseEntity<ProblemDetail> notFound = handler.notFound(
        new ElectionNotFoundForRegistrationException(ELECTION_ID), request);
    ResponseEntity<ProblemDetail> notEligible = handler.notEligible(
        new CitizenNotFoundForRegistrationException(USER_ID), request);

    assertEquals(HttpStatus.NOT_FOUND, notFound.getStatusCode());
    assertEquals("No se encontró la elección con ID: " + ELECTION_ID,
        notFound.getBody().getDetail());
    assertEquals(HttpStatus.UNPROCESSABLE_CONTENT, notEligible.getStatusCode());
    assertEquals("RENAP no encontró los datos del ciudadano asociado al usuario con ID: "
        + USER_ID, notEligible.getBody().getDetail());
    assertEquals("/v1/elections/1/register", notEligible.getBody().getInstance().toString());
  }

  @Test
  void returnsConflictProblemDetailsForDuplicateAndUnavailableCapacity() {
    HttpServletRequest request = request();

    ResponseEntity<ProblemDetail> duplicate = handler.conflict(
        new AlreadyRegisteredForElectionException(ELECTION_ID, USER_ID), request);
    ResponseEntity<ProblemDetail> noCapacity = handler.conflict(
        new ElectoralTableCapacityUnavailableException(TABLE_ID), request);

    assertEquals(HttpStatus.CONFLICT, duplicate.getStatusCode());
    assertEquals("El usuario con ID " + USER_ID + " ya está empadronado en la elección "
        + ELECTION_ID + ".", duplicate.getBody().getDetail());
    assertEquals(HttpStatus.CONFLICT, noCapacity.getStatusCode());
    assertEquals("/v1/elections/1/register", noCapacity.getBody().getInstance().toString());
  }

  private HttpServletRequest request() {
    HttpServletRequest request = mock(HttpServletRequest.class);
    when(request.getRequestURI()).thenReturn("/v1/elections/1/register");
    return request;
  }
}

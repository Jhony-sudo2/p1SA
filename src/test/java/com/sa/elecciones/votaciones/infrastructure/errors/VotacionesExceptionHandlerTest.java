package com.sa.elecciones.votaciones.infrastructure.errors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.mockito.Mockito.when;

import com.sa.elecciones.votaciones.application.exception.VotacionesConflictException;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;

class VotacionesExceptionHandlerTest {
  private final VotacionesExceptionHandler handler = new VotacionesExceptionHandler();

  @Test
  void mapsVotingConflictToProblemDetails() {
    HttpServletRequest request = org.mockito.Mockito.mock(HttpServletRequest.class);
    when(request.getRequestURI()).thenReturn("/v1/elections/1/votes");

    ResponseEntity<ProblemDetail> response =
        handler.conflict(new VotacionesConflictException("Already voted"), request);

    assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
    assertInstanceOf(ProblemDetail.class, response.getBody());
    assertEquals("Already voted", response.getBody().getDetail());
    assertEquals("/v1/elections/1/votes", response.getBody().getInstance().toString());
  }
}

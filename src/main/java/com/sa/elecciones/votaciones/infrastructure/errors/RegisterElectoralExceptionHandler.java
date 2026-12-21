package com.sa.elecciones.votaciones.infrastructure.errors;

import com.sa.elecciones.votaciones.feat.registerelectoral.application.error.AlreadyRegisteredForElectionException;
import com.sa.elecciones.votaciones.feat.registerelectoral.application.error.CitizenNotFoundForRegistrationException;
import com.sa.elecciones.votaciones.feat.registerelectoral.application.error.ElectionInvalidStateForRegistrationException;
import com.sa.elecciones.votaciones.feat.registerelectoral.application.error.ElectionNotFoundForRegistrationException;
import com.sa.elecciones.votaciones.feat.registerelectoral.application.error.TablesNotFoundException;
import com.sa.elecciones.votaciones.feat.registerelectoral.application.error.UserInvalidAgeException;
import com.sa.elecciones.votaciones.feat.registerelectoral.application.error.UserInvalidException;
import com.sa.elecciones.votaciones.feat.registerelectoral.application.error.UserNotFoundForRegistrationException;
import com.sa.elecciones.votaciones.application.api.ElectoralTableCapacityUnavailableException;
import jakarta.servlet.http.HttpServletRequest;
import java.net.URI;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class RegisterElectoralExceptionHandler {
  @ExceptionHandler({
      UserNotFoundForRegistrationException.class,
      ElectionNotFoundForRegistrationException.class
  })
  public ResponseEntity<ProblemDetail> notFound(
      RuntimeException exception, HttpServletRequest request) {
    return respond(HttpStatus.NOT_FOUND, exception.getMessage(), request);
  }

  @ExceptionHandler({
      CitizenNotFoundForRegistrationException.class,
      UserInvalidAgeException.class,
      UserInvalidException.class
  })
  public ResponseEntity<ProblemDetail> notEligible(
      RuntimeException exception, HttpServletRequest request) {
    return respond(HttpStatus.UNPROCESSABLE_CONTENT, exception.getMessage(), request);
  }

  @ExceptionHandler({
      AlreadyRegisteredForElectionException.class,
      ElectionInvalidStateForRegistrationException.class,
      TablesNotFoundException.class,
      ElectoralTableCapacityUnavailableException.class
  })
  public ResponseEntity<ProblemDetail> conflict(
      RuntimeException exception, HttpServletRequest request) {
    return respond(HttpStatus.CONFLICT, exception.getMessage(), request);
  }

  private ResponseEntity<ProblemDetail> respond(
      HttpStatus status, String detail, HttpServletRequest request) {
    ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
    problem.setTitle(status.getReasonPhrase());
    problem.setInstance(URI.create(request.getRequestURI()));
    return ResponseEntity.status(status).body(problem);
  }
}

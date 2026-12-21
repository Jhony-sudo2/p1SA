package com.sa.elecciones.votaciones.infrastructure.errors;

import com.sa.elecciones.votaciones.application.exception.VotacionesConflictException;
import com.sa.elecciones.votaciones.application.exception.VotacionesForbiddenException;
import com.sa.elecciones.votaciones.application.exception.VotacionesNotFoundException;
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
@Order(Ordered.HIGHEST_PRECEDENCE + 1)
public class VotacionesExceptionHandler {
  @ExceptionHandler(VotacionesNotFoundException.class)
  public ResponseEntity<ProblemDetail> notFound(
      VotacionesNotFoundException exception, HttpServletRequest request) {
    return respond(HttpStatus.NOT_FOUND, exception.getMessage(), request);
  }

  @ExceptionHandler(VotacionesForbiddenException.class)
  public ResponseEntity<ProblemDetail> forbidden(
      VotacionesForbiddenException exception, HttpServletRequest request) {
    return respond(HttpStatus.FORBIDDEN, exception.getMessage(), request);
  }

  @ExceptionHandler(VotacionesConflictException.class)
  public ResponseEntity<ProblemDetail> conflict(
      VotacionesConflictException exception, HttpServletRequest request) {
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

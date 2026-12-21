package com.sa.elecciones.elections.infrastructure.errors;

import com.sa.elecciones.elections.application.exception.ElectionConflictException;
import com.sa.elecciones.elections.application.exception.ElectionForbiddenException;
import com.sa.elecciones.elections.application.exception.ElectionNotFoundException;
import com.sa.elecciones.elections.application.exception.FileStorageUnavailableException;
import com.sa.elecciones.elections.application.exception.ResultsModuleUnavailableException;
import com.sa.elecciones.elections.application.exception.StoredFileNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import java.net.URI;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class ElectionExceptionHandler {
  @ExceptionHandler({ElectionNotFoundException.class, StoredFileNotFoundException.class})
  public ResponseEntity<ProblemDetail> notFound(RuntimeException exception,
      HttpServletRequest request) {
    return respond(HttpStatus.NOT_FOUND, exception.getMessage(), request);
  }

  @ExceptionHandler(ElectionForbiddenException.class)
  public ResponseEntity<ProblemDetail> forbidden(ElectionForbiddenException exception,
      HttpServletRequest request) {
    return respond(HttpStatus.FORBIDDEN, exception.getMessage(), request);
  }

  @ExceptionHandler({ElectionConflictException.class, DataIntegrityViolationException.class,
      ObjectOptimisticLockingFailureException.class})
  public ResponseEntity<ProblemDetail> conflict(RuntimeException exception,
      HttpServletRequest request) {
    String detail = exception instanceof ElectionConflictException
        ? exception.getMessage() : "The request conflicts with current election data";
    return respond(HttpStatus.CONFLICT, detail, request);
  }

  @ExceptionHandler({FileStorageUnavailableException.class, ResultsModuleUnavailableException.class})
  public ResponseEntity<ProblemDetail> unavailable(RuntimeException exception,
      HttpServletRequest request) {
    return respond(HttpStatus.SERVICE_UNAVAILABLE, exception.getMessage(), request);
  }

  private ResponseEntity<ProblemDetail> respond(HttpStatus status, String detail,
      HttpServletRequest request) {
    ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
    problem.setTitle(status.getReasonPhrase());
    problem.setInstance(URI.create(request.getRequestURI()));
    return ResponseEntity.status(status).body(problem);
  }
}

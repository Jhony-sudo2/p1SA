package com.sa.elecciones.shared.errors;

import com.sa.elecciones.shared.security.errors.InvalidTokenException;
import com.sa.elecciones.territories.application.exception.TerritoryNotFoundException;
import com.sa.elecciones.users.application.exception.CuiDisabledException;
import com.sa.elecciones.users.application.exception.EmailAlreadyExistsException;
import jakarta.servlet.http.HttpServletRequest;
import java.net.URI;
import java.util.LinkedHashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.ErrorResponse;
import org.springframework.web.HttpMediaTypeNotAcceptableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.ServletRequestBindingException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {
  private static final Logger LOGGER = LoggerFactory.getLogger(GlobalExceptionHandler.class);

  @ExceptionHandler(InvalidUserException.class)
  public ResponseEntity<ProblemDetail> handleInvalidUser(
      InvalidUserException exception, HttpServletRequest request) {
    return respond(HttpStatus.UNAUTHORIZED, exception.getMessage(), request);
  }

  @ExceptionHandler(InvalidTokenException.class)
  public ResponseEntity<ProblemDetail> handleInvalidToken(HttpServletRequest request) {
    return respond(HttpStatus.UNAUTHORIZED, "Token is invalid or expired", request);
  }

  @ExceptionHandler(AccessDeniedException.class)
  public ResponseEntity<ProblemDetail> handleAccessDenied(HttpServletRequest request) {
    return respond(HttpStatus.FORBIDDEN, "Access denied", request);
  }

  @ExceptionHandler(TerritoryNotFoundException.class)
  public ResponseEntity<ProblemDetail> handleTerritoryNotFound(
      TerritoryNotFoundException exception, HttpServletRequest request) {
    return respond(HttpStatus.NOT_FOUND, exception.getMessage(), request);
  }

  @ExceptionHandler(CuiDisabledException.class)
  public ResponseEntity<ProblemDetail> handleCuiDisabled(
      CuiDisabledException exception, HttpServletRequest request) {
    return respond(HttpStatus.FORBIDDEN, exception.getMessage(), request);
  }

  @ExceptionHandler({ConflictException.class, EmailAlreadyExistsException.class})
  public ResponseEntity<ProblemDetail> handleConflict(
      RuntimeException exception, HttpServletRequest request) {
    return respond(HttpStatus.CONFLICT, exception.getMessage(), request);
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ProblemDetail> handleValidation(
      MethodArgumentNotValidException exception, HttpServletRequest request) {
    Map<String, String> errors = new LinkedHashMap<>();
    for (FieldError fieldError : exception.getBindingResult().getFieldErrors()) {
      String message = fieldError.getDefaultMessage();
      errors.putIfAbsent(fieldError.getField(), message == null ? "Invalid value" : message);
    }

    ProblemDetail problem =
        createProblem(HttpStatus.BAD_REQUEST, "Request validation failed", request);
    problem.setProperty("errors", errors);
    return ResponseEntity.badRequest().body(problem);
  }

  @ExceptionHandler(HttpMessageNotReadableException.class)
  public ResponseEntity<ProblemDetail> handleUnreadableRequest(HttpServletRequest request) {
    return respond(HttpStatus.BAD_REQUEST, "Request body is missing or malformed", request);
  }

  @ExceptionHandler(IllegalArgumentException.class)
  public ResponseEntity<ProblemDetail> handleIllegalArgument(
      IllegalArgumentException exception, HttpServletRequest request) {
    return respond(HttpStatus.BAD_REQUEST, exception.getMessage(), request);
  }

  @ExceptionHandler({
      NoResourceFoundException.class,
      HttpRequestMethodNotSupportedException.class,
      HttpMediaTypeNotSupportedException.class,
      HttpMediaTypeNotAcceptableException.class,
      ServletRequestBindingException.class,
      MissingServletRequestPartException.class,
      MaxUploadSizeExceededException.class})
  public ResponseEntity<ProblemDetail> handleSpringMvcError(
      Exception exception, HttpServletRequest request) {
    // Errores de enrutamiento y de enlace de Spring MVC: conservan su estado HTTP (404, 405, 415...).
    HttpStatus status = exception instanceof ErrorResponse errorResponse
        ? HttpStatus.resolve(errorResponse.getStatusCode().value())
        : null;
    HttpStatus resolved = status == null ? HttpStatus.BAD_REQUEST : status;
    return respond(resolved, resolved.getReasonPhrase(), request);
  }

  @ExceptionHandler(MethodArgumentTypeMismatchException.class)
  public ResponseEntity<ProblemDetail> handleTypeMismatch(
      MethodArgumentTypeMismatchException exception, HttpServletRequest request) {
    return respond(HttpStatus.BAD_REQUEST, "Invalid value for parameter " + exception.getName(), request);
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<ProblemDetail> handleUnexpected(
      Exception exception, HttpServletRequest request) {
    LOGGER.error("Unhandled exception while processing {}", request.getRequestURI(), exception);
    return respond(HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred", request);
  }

  private ResponseEntity<ProblemDetail> respond(
      HttpStatus status, String detail, HttpServletRequest request) {
    return ResponseEntity.status(status).body(createProblem(status, detail, request));
  }

  private ProblemDetail createProblem(
      HttpStatus status, String detail, HttpServletRequest request) {
    ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
    problem.setTitle(status.getReasonPhrase());
    problem.setInstance(URI.create(request.getRequestURI()));
    return problem;
  }

}

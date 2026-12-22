package com.sa.elecciones.shared.errors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.sa.elecciones.shared.security.errors.InvalidTokenException;
import com.sa.elecciones.territories.application.exception.TerritoryNotFoundException;
import com.sa.elecciones.users.application.exception.CuiDisabledException;
import com.sa.elecciones.users.application.exception.EmailAlreadyExistsException;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

class GlobalExceptionHandlerTest {
  private final GlobalExceptionHandler handler = new GlobalExceptionHandler();
  private HttpServletRequest request;

  @BeforeEach
  void setUp() {
    request = mock(HttpServletRequest.class);
    when(request.getRequestURI()).thenReturn("/api/example");
  }

  @Test
  void mapsAuthenticationAuthorizationAndTerritoryErrors() {
    assertProblem(handler.handleInvalidUser(new InvalidUserException("Invalid user"), request),
        HttpStatus.UNAUTHORIZED, "Invalid user");
    assertProblem(handler.handleInvalidToken(request), HttpStatus.UNAUTHORIZED,
        "Token is invalid or expired");
    assertProblem(handler.handleInvalidToken(request),
        HttpStatus.UNAUTHORIZED, "Token is invalid or expired");
    assertProblem(handler.handleAccessDenied(request), HttpStatus.FORBIDDEN, "Access denied");
    assertProblem(handler.handleTerritoryNotFound(
        new TerritoryNotFoundException("Municipality not found"), request),
        HttpStatus.NOT_FOUND, "Municipality not found");
    assertProblem(handler.handleCuiDisabled(new CuiDisabledException("123"), request),
        HttpStatus.FORBIDDEN, "CUI 123 is disabled");
  }

  @Test
  void mapsConflictsMalformedRequestsAndIllegalArguments() {
    assertProblem(handler.handleConflict(new ConflictException("duplicate"), request),
        HttpStatus.CONFLICT, "duplicate");
    assertProblem(handler.handleConflict(new EmailAlreadyExistsException("a@example.com"), request),
        HttpStatus.CONFLICT, "Email already exists: a@example.com");
    assertProblem(handler.handleUnreadableRequest(request), HttpStatus.BAD_REQUEST,
        "Request body is missing or malformed");
    assertProblem(handler.handleIllegalArgument(new IllegalArgumentException("Invalid range"), request),
        HttpStatus.BAD_REQUEST, "Invalid range");
  }

  @Test
  void returnsFieldValidationMessagesAndFallbackForMissingMessage() {
    MethodArgumentNotValidException exception = mock(MethodArgumentNotValidException.class);
    BindingResult bindingResult = mock(BindingResult.class);
    when(exception.getBindingResult()).thenReturn(bindingResult);
    when(bindingResult.getFieldErrors()).thenReturn(List.of(
        new FieldError("request", "email", "Must be a valid email"),
        new FieldError("request", "name", null)));

    ResponseEntity<ProblemDetail> result = handler.handleValidation(exception, request);

    assertProblem(result, HttpStatus.BAD_REQUEST, "Request validation failed");
    assertEquals(Map.of("email", "Must be a valid email", "name", "Invalid value"),
        result.getBody().getProperties().get("errors"));
  }

  @Test
  void hidesUnexpectedExceptionDetailsFromResponse() {
    ResponseEntity<ProblemDetail> result = handler.handleUnexpected(
        new IllegalStateException("database credentials"), request);
    assertProblem(result, HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred");
  }

  @Test
  void keepsSpringMvcRoutingStatusesInsteadOfReturning500() {
    assertProblem(handler.handleSpringMvcError(
            new org.springframework.web.servlet.resource.NoResourceFoundException(
                org.springframework.http.HttpMethod.GET, "/api/actuator/health", "actuator/health"),
            request),
        HttpStatus.NOT_FOUND, "Not Found");
    assertProblem(handler.handleSpringMvcError(
            new org.springframework.web.HttpRequestMethodNotSupportedException("DELETE"), request),
        HttpStatus.METHOD_NOT_ALLOWED, "Method Not Allowed");
    assertProblem(handler.handleSpringMvcError(
            new org.springframework.web.bind.MissingServletRequestParameterException("fileId", "String"),
            request),
        HttpStatus.BAD_REQUEST, "Bad Request");
    assertProblem(handler.handleSpringMvcError(new IllegalStateException("not an ErrorResponse"), request),
        HttpStatus.BAD_REQUEST, "Bad Request");
    org.springframework.web.method.annotation.MethodArgumentTypeMismatchException mismatch =
        new org.springframework.web.method.annotation.MethodArgumentTypeMismatchException(
            "abc", Long.class, "electionId", null, null);
    assertProblem(handler.handleTypeMismatch(mismatch, request),
        HttpStatus.BAD_REQUEST, "Invalid value for parameter electionId");
  }

  private void assertProblem(ResponseEntity<ProblemDetail> response, HttpStatus status,
      String detail) {
    assertEquals(status, response.getStatusCode());
    assertEquals(detail, response.getBody().getDetail());
    assertEquals(status.getReasonPhrase(), response.getBody().getTitle());
    assertEquals("/api/example", response.getBody().getInstance().toString());
  }
}

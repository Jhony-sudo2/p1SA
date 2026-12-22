package com.sa.elecciones.shared.configs;

import com.sa.elecciones.shared.security.errors.InvalidTokenException;
import com.sa.elecciones.shared.security.model.VerifiedToken;
import com.sa.elecciones.shared.security.port.ITokenVerifier;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class HeaderAuthInterceptor implements HandlerInterceptor {
  private final ITokenVerifier tokenVerifier;

  public HeaderAuthInterceptor(ITokenVerifier tokenVerifier) {
    this.tokenVerifier = tokenVerifier;
  }

  @Override
  public boolean preHandle(
      HttpServletRequest request, HttpServletResponse response, Object handler) {
    String path = request.getRequestURI();
    String authHeader = request.getHeader("Authorization");
    if (isPublic(path, request.getMethod())
        && (authHeader == null || !authHeader.startsWith("Bearer "))) {
      return true;
    }
    if (authHeader == null || !authHeader.startsWith("Bearer ")) {
      return unauthorized(request, response);
    }

    String token = authHeader.substring(7);
    try {
      VerifiedToken verifiedToken = tokenVerifier.verify(token);
      if (verifiedToken.isServiceToken()) {
        request.setAttribute("service", verifiedToken.serviceName());
        request.setAttribute("authType", verifiedToken.authType());
        return true;
      }

      if (verifiedToken.userId() == null) {
        return unauthorized(request, response);
      }
      request.setAttribute("userId", verifiedToken.userId());
      request.setAttribute("roles", verifiedToken.roles());
      return true;
    } catch (InvalidTokenException exception) {
      return unauthorized(request, response);
    }
  }

  private boolean isPublic(String path, String method) {
    return "/v1/login".equals(path) || path.startsWith("/api/v1/auth")
        || (path.startsWith("/api/v1/document-types") && "GET".equals(method))
        || path.startsWith("/api/v3/api-docs")
        || path.startsWith("/api/swagger-ui")
        || "/api/swagger-ui.html".equals(path)
        || path.startsWith("/api/webjars")
        || path.startsWith("/api/v1/login")
        || path.startsWith("/api/v1/users") && "POST".equals(method)
        || "GET".equals(method) && path.matches(".*/v1/elections/[^/]+/catalog")
        || "GET".equals(method) && path.matches(".*/v1/elections/[^/]+/participation")
        || "GET".equals(method) && path.matches(".*/v1/elections/[^/]+/results/(preliminary|final)");
  }

  private boolean unauthorized(HttpServletRequest request, HttpServletResponse response) {
    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
    response.setContentType("application/problem+json");
    response.setCharacterEncoding("UTF-8");
    response.setHeader("WWW-Authenticate", "Bearer");
    try {
      response.getWriter().write("{\"type\":\"about:blank\",\"title\":\"Unauthorized\",\"status\":401,"
          + "\"detail\":\"A valid Bearer token is required\",\"instance\":\""
          + escape(request.getRequestURI()) + "\"}");
    } catch (java.io.IOException ignored) {
      // The status code is already set; the body is best effort.
    }
    return false;
  }

  private static String escape(String value) {
    return value == null ? "" : value.replace("\\", "\\\\").replace("\"", "\\\"");
  }
}

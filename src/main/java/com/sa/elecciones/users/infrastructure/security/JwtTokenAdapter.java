package com.sa.elecciones.users.infrastructure.security;

import com.sa.elecciones.shared.security.errors.InvalidTokenException;
import com.sa.elecciones.shared.security.model.IssuedToken;
import com.sa.elecciones.shared.security.model.VerifiedToken;
import com.sa.elecciones.shared.security.port.IServiceTokenIssuer;
import com.sa.elecciones.shared.security.port.ITokenVerifier;
import com.sa.elecciones.users.application.model.AuthenticatedUser;
import com.sa.elecciones.users.application.port.out.ITokenIssuer;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import java.security.Key;
import java.time.Instant;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class JwtTokenAdapter implements ITokenIssuer, ITokenVerifier, IServiceTokenIssuer {
  private static final String SERVICE_TOKEN_TYPE = "SERVICE";
  private static final long SERVICE_TOKEN_EXPIRATION_MILLIS = 3L * 60L * 1000L;

  private final Key signingKey;
  private final long jwtExpirationMillis;

  public JwtTokenAdapter(
      @Value("${security.jwt.secret-key}") String secretKey,
      @Value("${security.jwt.expiration-time}") long jwtExpirationMillis) {
    byte[] keyBytes = Decoders.BASE64.decode(secretKey);
    this.signingKey = Keys.hmacShaKeyFor(keyBytes);
    this.jwtExpirationMillis = jwtExpirationMillis;
  }

  @Override
  public IssuedToken issue(AuthenticatedUser user) {
    Instant issuedAt = Instant.now();
    Instant expiresAt = issuedAt.plusMillis(jwtExpirationMillis);
    String token =
        Jwts.builder()
            .claim("userId", user.id())
            .claim("cui", user.cui())
            .claim("roles", user.authorities())
            .setSubject(user.email())
            .setIssuedAt(Date.from(issuedAt))
            .setExpiration(Date.from(expiresAt))
            .signWith(signingKey, SignatureAlgorithm.HS256)
            .compact();
    return new IssuedToken(token, expiresAt);
  }

  @Override
  public IssuedToken issueServiceToken(String serviceName) {
    if (serviceName == null || serviceName.isBlank()) {
      throw new IllegalArgumentException("El nombre del servicio es obligatorio");
    }

    Instant issuedAt = Instant.now();
    Instant expiresAt = issuedAt.plusMillis(SERVICE_TOKEN_EXPIRATION_MILLIS);
    String token =
        Jwts.builder()
            .claim("type", SERVICE_TOKEN_TYPE)
            .setSubject(serviceName)
            .setIssuedAt(Date.from(issuedAt))
            .setExpiration(Date.from(expiresAt))
            .signWith(signingKey, SignatureAlgorithm.HS256)
            .compact();
    return new IssuedToken(token, expiresAt);
  }

  @Override
  public VerifiedToken verify(String token) {
    try {
      Claims claims =
          Jwts.parserBuilder()
              .setSigningKey(signingKey)
              .build()
              .parseClaimsJws(token)
              .getBody();
      String tokenType = claims.get("type", String.class);

      if (SERVICE_TOKEN_TYPE.equals(tokenType)) {
        String serviceName = claims.getSubject();
        if (serviceName == null || serviceName.isBlank()) {
          throw new InvalidTokenException("El token de servicio no contiene sujeto");
        }
        return new VerifiedToken(null, SERVICE_TOKEN_TYPE, serviceName, List.of());
      }

      Object userIdClaim = claims.get("userId");
      if (userIdClaim == null) {
        throw new InvalidTokenException("El token no contiene identificador de usuario");
      }

      Long userId = Long.valueOf(userIdClaim.toString());
      List<String> roles = extractRoles(claims.get("roles"));
      return new VerifiedToken(userId, "USER", null, roles);
    } catch (JwtException | IllegalArgumentException exception) {
      throw new InvalidTokenException("El token no es vÃ¡lido", exception);
    }
  }

  private List<String> extractRoles(Object rolesClaim) {
    if (rolesClaim instanceof Collection<?>) {
      Collection<?> roleValues = (Collection<?>) rolesClaim;
      return roleValues.stream().map(String::valueOf).toList();
    }
    if (rolesClaim instanceof String) {
      String roleValue = (String) rolesClaim;
      return List.of(roleValue.split(","));
    }
    return List.of();
  }
}
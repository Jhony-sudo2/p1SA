package com.sa.elecciones.users.infrastructure.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.sa.elecciones.shared.security.errors.InvalidTokenException;
import com.sa.elecciones.shared.security.model.IssuedToken;
import com.sa.elecciones.shared.security.model.VerifiedToken;
import com.sa.elecciones.users.application.model.AuthenticatedUser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Encoders;
import io.jsonwebtoken.security.Keys;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class JwtTokenAdapterTest {
  private static final String RAW_KEY = "01234567890123456789012345678901";
  private static final String SECRET_KEY = Encoders.BASE64.encode(RAW_KEY.getBytes());

  private JwtTokenAdapter adapter;

  @BeforeEach
  void setUp() {
    adapter = new JwtTokenAdapter(SECRET_KEY, 60_000L);
  }

  @Test
  void issuesAndVerifiesUserTokenWithIdentityAndRoles() {
    AuthenticatedUser user = new AuthenticatedUser(42L, "1234567890123", "person@example.com",
        "Ana", "Perez", List.of("ROLE_USER", "ROLE_ADMIN"));

    IssuedToken issued = adapter.issue(user);
    VerifiedToken verified = adapter.verify(issued.value());

    assertTrue(issued.expiresAt().isAfter(Instant.now()));
    assertEquals(42L, verified.userId());
    assertEquals("USER", verified.authType());
    assertEquals(List.of("ROLE_USER", "ROLE_ADMIN"), verified.roles());
    assertFalse(verified.isServiceToken());
  }

  @Test
  void issuesAndVerifiesServiceTokenAndRejectsBlankServiceName() {
    IssuedToken issued = adapter.issueServiceToken("territories");
    VerifiedToken verified = adapter.verify(issued.value());

    assertTrue(verified.isServiceToken());
    assertEquals("territories", verified.serviceName());
    assertTrue(issued.expiresAt().isAfter(Instant.now()));
    assertThrows(IllegalArgumentException.class, () -> adapter.issueServiceToken(" "));
    assertThrows(IllegalArgumentException.class, () -> adapter.issueServiceToken(null));
  }

  @Test
  void rejectsMalformedExpiredOrMissingUserIdTokens() {
    assertThrows(InvalidTokenException.class, () -> adapter.verify("not-a-jwt"));

    String expiredToken = Jwts.builder()
        .setSubject("person@example.com")
        .setIssuedAt(Date.from(Instant.now().minusSeconds(120)))
        .setExpiration(Date.from(Instant.now().minusSeconds(60)))
        .signWith(Keys.hmacShaKeyFor(RAW_KEY.getBytes()), SignatureAlgorithm.HS256)
        .compact();
    assertThrows(InvalidTokenException.class, () -> adapter.verify(expiredToken));

    String tokenWithoutUserId = Jwts.builder()
        .setSubject("person@example.com")
        .setIssuedAt(new Date())
        .setExpiration(Date.from(Instant.now().plusSeconds(60)))
        .signWith(Keys.hmacShaKeyFor(RAW_KEY.getBytes()), SignatureAlgorithm.HS256)
        .compact();
    assertThrows(InvalidTokenException.class, () -> adapter.verify(tokenWithoutUserId));
  }

  @Test
  void parsesStringRolesAndTreatsMissingRolesAsEmpty() {
    String stringRolesToken = Jwts.builder()
        .claim("userId", 9L)
        .claim("roles", "ROLE_USER,ROLE_ADMIN")
        .setSubject("person@example.com")
        .setIssuedAt(new Date())
        .setExpiration(Date.from(Instant.now().plusSeconds(60)))
        .signWith(Keys.hmacShaKeyFor(RAW_KEY.getBytes()), SignatureAlgorithm.HS256)
        .compact();
    String noRolesToken = Jwts.builder()
        .claim("userId", 10L)
        .setSubject("person@example.com")
        .setIssuedAt(new Date())
        .setExpiration(Date.from(Instant.now().plusSeconds(60)))
        .signWith(Keys.hmacShaKeyFor(RAW_KEY.getBytes()), SignatureAlgorithm.HS256)
        .compact();

    assertEquals(List.of("ROLE_USER", "ROLE_ADMIN"), adapter.verify(stringRolesToken).roles());
    assertEquals(List.of(), adapter.verify(noRolesToken).roles());
  }
}

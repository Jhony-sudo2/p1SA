package com.sa.elecciones.users;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.sa.elecciones.shared.security.model.IssuedToken;
import com.sa.elecciones.users.application.model.AuthenticatedUser;
import com.sa.elecciones.users.application.port.out.ICredentialAuthenticator;
import com.sa.elecciones.users.application.port.out.ITokenIssuer;
import com.sa.elecciones.users.features.auth.application.LoginCommand;
import com.sa.elecciones.users.features.auth.application.LoginResult;
import com.sa.elecciones.users.features.auth.application.LoginUseCase;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class LoginUseCaseTest {
  @Mock private ICredentialAuthenticator credentialAuthenticator;
  @Mock private ITokenIssuer tokenIssuer;
  @InjectMocks private LoginUseCase useCase;

  @Test
  void authenticatesUserAndBuildsLoginResultFromIssuedToken() {
    AuthenticatedUser user = new AuthenticatedUser(42L, "1234567890123", "person@example.com",
        "Ana", "Perez", List.of("ROLE_USER"));
    Instant expiry = Instant.parse("2027-01-01T12:00:00Z");
    when(credentialAuthenticator.authenticate("1234567890123", "secret")).thenReturn(user);
    when(tokenIssuer.issue(user)).thenReturn(new IssuedToken("signed.jwt", expiry));

    LoginResult result = useCase.execute(new LoginCommand("1234567890123", "secret"));

    assertEquals("signed.jwt", result.jwtToken());
    assertEquals(expiry, result.expiresAt());
    assertEquals(42L, result.userId());
    assertEquals("1234567890123", result.cui());
    assertEquals("person@example.com", result.email());
    assertEquals("Ana", result.name());
    assertEquals("Perez", result.lastName());
    verify(tokenIssuer).issue(user);
  }

  @Test
  void doesNotIssueTokenWhenAuthenticationFails() {
    when(credentialAuthenticator.authenticate("1234567890123", "bad-password"))
        .thenThrow(new IllegalArgumentException("Invalid credentials"));

    assertThrows(IllegalArgumentException.class,
        () -> useCase.execute(new LoginCommand("1234567890123", "bad-password")));
    verify(tokenIssuer, never()).issue(org.mockito.ArgumentMatchers.any(AuthenticatedUser.class));
  }
}

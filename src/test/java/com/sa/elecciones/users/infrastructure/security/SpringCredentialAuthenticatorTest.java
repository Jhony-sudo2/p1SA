package com.sa.elecciones.users.infrastructure.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.sa.elecciones.shared.errors.InvalidUserException;
import com.sa.elecciones.users.application.model.AuthenticatedUser;
import com.sa.elecciones.users.infrastructure.persistence.Role;
import com.sa.elecciones.users.infrastructure.persistence.UserEntity;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;

@ExtendWith(MockitoExtension.class)
class SpringCredentialAuthenticatorTest {
  @Mock private AuthenticationManager authenticationManager;
  @Mock private Authentication authentication;
  @InjectMocks private SpringCredentialAuthenticator authenticator;

  @Test
  void convertsAuthenticatedUserEntityToApplicationModel() {
    UserEntity user = user(Role.ADMIN);
    when(authenticationManager.authenticate(any(Authentication.class))).thenReturn(authentication);
    when(authentication.getPrincipal()).thenReturn(user);

    AuthenticatedUser result = authenticator.authenticate(user.getCui(), "secret");

    assertEquals(user.getId(), result.id());
    assertEquals(user.getCui(), result.cui());
    assertEquals(user.getEmail(), result.email());
    assertEquals(user.getName(), result.name());
    assertEquals(user.getLastName(), result.lastName());
    assertEquals(1, result.authorities().size());
    assertEquals("ROLE_ADMIN", result.authorities().get(0));
  }

  @Test
  void mapsNullRoleToEmptyAuthorities() {
    UserEntity user = user(null);
    when(authenticationManager.authenticate(any(Authentication.class))).thenReturn(authentication);
    when(authentication.getPrincipal()).thenReturn(user);

    AuthenticatedUser result = authenticator.authenticate(user.getCui(), "secret");
    assertEquals(0, result.authorities().size());
  }

  @Test
  void rejectsBadCredentialsAndUnsupportedPrincipal() {
    when(authenticationManager.authenticate(any(Authentication.class)))
        .thenThrow(new BadCredentialsException("bad credentials"));
    assertThrows(InvalidUserException.class, () -> authenticator.authenticate("123", "bad"));

    when(authenticationManager.authenticate(any(Authentication.class))).thenReturn(authentication);
    when(authentication.getPrincipal()).thenReturn("not-a-user-entity");
    assertThrows(InvalidUserException.class, () -> authenticator.authenticate("123", "secret"));
  }

  private UserEntity user(Role role) {
    UserEntity user = new UserEntity();
    user.setId(42L);
    user.setCui("1234567890123");
    user.setName("Ana");
    user.setLastName("Perez");
    user.setEmail("person@example.com");
    user.setPassword("hashed");
    user.setRole(role);
    user.setActive(true);
    return user;
  }
}

package com.sa.elecciones.users.infrastructure.security;

import com.sa.elecciones.shared.errors.InvalidUserException;
import com.sa.elecciones.users.application.model.AuthenticatedUser;
import com.sa.elecciones.users.application.port.out.ICredentialAuthenticator;
import com.sa.elecciones.users.infrastructure.persistence.UserEntity;
import java.util.List;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Component;

@Component
public class SpringCredentialAuthenticator implements ICredentialAuthenticator {
  private final AuthenticationManager authenticationManager;

  public SpringCredentialAuthenticator(AuthenticationManager authenticationManager) {
    this.authenticationManager = authenticationManager;
  }

  @Override
  public AuthenticatedUser authenticate(String cui, String password) {
    final Object principal;
    try {
      principal =
          authenticationManager
              .authenticate(new UsernamePasswordAuthenticationToken(cui, password))
              .getPrincipal();
    } catch (AuthenticationException exception) {
      throw new InvalidUserException("Invalid credentials");
    }

    if (!(principal instanceof UserEntity)) {
      throw new InvalidUserException("Invalid authenticated principal");
    }

    UserEntity userEntity = (UserEntity) principal;
    List<String> authorities =
        userEntity.getRole() == null
            ? List.of()
            : userEntity.getAuthorities().stream()
                .map(authority -> authority.getAuthority())
                .toList();

    return new AuthenticatedUser(
        userEntity.getId(),
        userEntity.getCui(),
        userEntity.getEmail(),
        userEntity.getName(),
        userEntity.getLastName(),
        authorities);
  }
}
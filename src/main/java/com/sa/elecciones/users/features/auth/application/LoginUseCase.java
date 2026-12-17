package com.sa.elecciones.users.features.auth.application;

import com.sa.elecciones.shared.security.model.IssuedToken;
import com.sa.elecciones.users.application.model.AuthenticatedUser;
import com.sa.elecciones.users.application.port.out.ICredentialAuthenticator;
import com.sa.elecciones.users.application.port.out.ITokenIssuer;
import org.springframework.stereotype.Service;

@Service
public class LoginUseCase {
  private final ICredentialAuthenticator credentialAuthenticator;
  private final ITokenIssuer tokenIssuer;

  public LoginUseCase(
      ICredentialAuthenticator credentialAuthenticator, ITokenIssuer tokenIssuer) {
    this.credentialAuthenticator = credentialAuthenticator;
    this.tokenIssuer = tokenIssuer;
  }

  public LoginResult execute(LoginCommand command) {
    AuthenticatedUser authenticatedUser =
        credentialAuthenticator.authenticate(command.cui(), command.password());
    IssuedToken issuedToken = tokenIssuer.issue(authenticatedUser);
    return new LoginResult(
        issuedToken.value(),
        issuedToken.expiresAt(),
        authenticatedUser.id(),
        authenticatedUser.cui(),
        authenticatedUser.email(),
        authenticatedUser.name(),
        authenticatedUser.lastName());
  }
}
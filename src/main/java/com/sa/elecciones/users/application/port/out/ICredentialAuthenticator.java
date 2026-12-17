package com.sa.elecciones.users.application.port.out;

import com.sa.elecciones.users.application.model.AuthenticatedUser;

public interface ICredentialAuthenticator {
  AuthenticatedUser authenticate(String cui, String password);
}
package com.sa.elecciones.users.application.port.out;

import com.sa.elecciones.shared.security.model.IssuedToken;
import com.sa.elecciones.users.application.model.AuthenticatedUser;

public interface ITokenIssuer {
  IssuedToken issue(AuthenticatedUser user);
}
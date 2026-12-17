package com.sa.elecciones.shared.security.port;

import com.sa.elecciones.shared.security.model.VerifiedToken;

public interface ITokenVerifier {
  VerifiedToken verify(String token);
}
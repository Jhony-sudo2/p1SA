package com.sa.elecciones.shared.security.port;

import com.sa.elecciones.shared.security.model.IssuedToken;

public interface IServiceTokenIssuer {
  IssuedToken issueServiceToken(String serviceName);
}
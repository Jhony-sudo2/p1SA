package com.sa.elecciones.elections.application.port.out;

import com.sa.elecciones.elections.application.model.ElectionChangeData;

public interface IElectionChangeRepository {
  ElectionChangeData saveElectionChange(ElectionChangeData change);
}

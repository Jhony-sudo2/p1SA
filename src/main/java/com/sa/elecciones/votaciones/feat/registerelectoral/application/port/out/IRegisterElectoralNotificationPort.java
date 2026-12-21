package com.sa.elecciones.votaciones.feat.registerelectoral.application.port.out;

import com.sa.elecciones.votaciones.application.model.ElectoralRegistrationCompletedData;

public interface IRegisterElectoralNotificationPort {
  void publish(ElectoralRegistrationCompletedData registration);
}

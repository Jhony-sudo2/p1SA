package com.sa.elecciones.votaciones.infrastructure.notifications;

import com.sa.elecciones.votaciones.application.model.ElectoralRegistrationCompletedData;
import com.sa.elecciones.votaciones.feat.registerelectoral.application.port.out.IRegisterElectoralNotificationPort;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
public class RegisterElectoralNotificationEventPublisher implements IRegisterElectoralNotificationPort {
  private final ApplicationEventPublisher eventPublisher;

  public RegisterElectoralNotificationEventPublisher(ApplicationEventPublisher eventPublisher) {
    this.eventPublisher = eventPublisher;
  }

  @Override
  public void publish(ElectoralRegistrationCompletedData registration) {
    eventPublisher.publishEvent(new ElectoralRegistrationCompletedEvent(registration));
  }
}

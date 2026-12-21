package com.sa.elecciones.votaciones.infrastructure.notifications;

import com.sa.elecciones.notifications.application.api.INotificationService;
import com.sa.elecciones.notifications.application.api.NotificationRequest;
import com.sa.elecciones.votaciones.application.model.ElectoralRegistrationCompletedData;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class RegisterElectoralNotificationListener {
  private static final Logger LOGGER =
      LoggerFactory.getLogger(RegisterElectoralNotificationListener.class);

  private final ObjectProvider<INotificationService> notificationServiceProvider;

  public RegisterElectoralNotificationListener(
      ObjectProvider<INotificationService> notificationServiceProvider) {
    this.notificationServiceProvider = notificationServiceProvider;
  }

  @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
  public void afterRegistration(ElectoralRegistrationCompletedEvent event) {
    ElectoralRegistrationCompletedData registration = event.registration();
    INotificationService notificationService = notificationServiceProvider.getIfAvailable();
    if (notificationService == null) {
      LOGGER.warn(
          "Notification module is not available; skipped electoral registration notification {}",
          registration.registrationId());
      return;
    }

    try {
      notificationService.send(
          new NotificationRequest(
              registration.recipientUserId(),
              "ELECTORAL_REGISTRATION_CONFIRMED",
              Map.of(
                  "registrationId", String.valueOf(registration.registrationId()),
                  "electionId", String.valueOf(registration.electionId()),
                  "municipalityCode", registration.municipalityCode(),
                  "pollingStationCode", registration.pollingStationCode(),
                  "electoralTableCode", registration.electoralTableCode(),
                  "registeredAt", registration.registeredAt().toString())));
    } catch (RuntimeException exception) {
      LOGGER.error(
          "Electoral registration notification failed for {}", registration.registrationId(), exception);
    }
  }
}

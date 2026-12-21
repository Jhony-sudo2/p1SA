package com.sa.elecciones.votaciones.infrastructure.notifications;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.sa.elecciones.notifications.application.api.INotificationService;
import com.sa.elecciones.notifications.application.api.NotificationRequest;
import com.sa.elecciones.votaciones.application.model.ElectoralRegistrationCompletedData;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;

class RegisterElectoralNotificationListenerTest {

  @Test
  void sendsRegistrationConfirmationAfterCompletion() {
    ObjectProvider<INotificationService> provider = mock(ObjectProvider.class);
    INotificationService notificationService = mock(INotificationService.class);
    when(provider.getIfAvailable()).thenReturn(notificationService);
    RegisterElectoralNotificationListener listener = new RegisterElectoralNotificationListener(provider);
    ElectoralRegistrationCompletedData registration = new ElectoralRegistrationCompletedData(
        90L, 1L, 7L, "0101", "CENTRO-01", "MESA-40",
        java.time.OffsetDateTime.parse("2027-05-20T00:00:00-06:00"));

    listener.afterRegistration(new ElectoralRegistrationCompletedEvent(registration));

    verify(notificationService).send(new NotificationRequest(7L, "ELECTORAL_REGISTRATION_CONFIRMED",
        Map.of("registrationId", "90", "electionId", "1", "municipalityCode", "0101",
            "pollingStationCode", "CENTRO-01", "electoralTableCode", "MESA-40",
            "registeredAt", "2027-05-20T00:00-06:00")));
  }

  @Test
  void skipsWhenNotificationModuleIsUnavailable() {
    ObjectProvider<INotificationService> provider = mock(ObjectProvider.class);
    when(provider.getIfAvailable()).thenReturn(null);
    INotificationService notificationService = mock(INotificationService.class);
    RegisterElectoralNotificationListener listener = new RegisterElectoralNotificationListener(provider);

    listener.afterRegistration(new ElectoralRegistrationCompletedEvent(registration()));

    verify(notificationService, never()).send(org.mockito.ArgumentMatchers.any());
  }

  @Test
  void notificationFailureDoesNotEscapeEventListener() {
    ObjectProvider<INotificationService> provider = mock(ObjectProvider.class);
    INotificationService notificationService = mock(INotificationService.class);
    when(provider.getIfAvailable()).thenReturn(notificationService);
    org.mockito.Mockito.doThrow(new IllegalStateException("SMTP unavailable"))
        .when(notificationService).send(org.mockito.ArgumentMatchers.any());
    RegisterElectoralNotificationListener listener = new RegisterElectoralNotificationListener(provider);

    assertDoesNotThrow(() -> listener.afterRegistration(
        new ElectoralRegistrationCompletedEvent(registration())));
  }

  private ElectoralRegistrationCompletedData registration() {
    return new ElectoralRegistrationCompletedData(
        90L, 1L, 7L, "0101", "CENTRO-01", "MESA-40",
        java.time.OffsetDateTime.parse("2027-05-20T00:00:00-06:00"));
  }
}

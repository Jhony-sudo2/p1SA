package com.sa.elecciones.notifications;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.sa.elecciones.notifications.application.api.NotificationRequest;
import com.sa.elecciones.notifications.application.model.NotificationRecordData;
import com.sa.elecciones.notifications.application.model.NotificationStatus;
import com.sa.elecciones.notifications.application.port.out.INotificationRepository;
import com.sa.elecciones.notifications.features.sendnotification.application.SendNotificationUseCase;
import com.sa.elecciones.notifications.features.sendnotification.application.port.out.IEmailSender;
import com.sa.elecciones.notifications.features.sendnotification.application.port.out.IRecipientDirectory;
import java.time.OffsetDateTime;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SendNotificationUseCaseTest {
  @Mock private IRecipientDirectory recipientDirectory;
  @Mock private IEmailSender emailSender;
  @Mock private INotificationRepository notificationRepository;

  @InjectMocks
  private SendNotificationUseCase useCase;

  @Test
  void resolvesUserEmailAndSendsRenderedMessage() {
    NotificationRequest request = new NotificationRequest(42L, "ELECTION_REVIEW_COMPLETED",
        Map.of("itemType", "PARTY", "itemId", "17", "state", "APROBADO", "reason", ""));
    when(recipientDirectory.findEmailByUserId(42L)).thenReturn("citizen@example.com");
    when(notificationRepository.createPending(
        42L, "citizen@example.com", "PARTY", "17", "ELECTION_REVIEW_COMPLETED"))
        .thenReturn(new NotificationRecordData(
            1L, 42L, "citizen@example.com", "PARTY", "17", "ELECTION_REVIEW_COMPLETED",
            NotificationStatus.PENDIENTE, 0, OffsetDateTime.now(), null, null));

    useCase.send(request);

    verify(emailSender).send(eq("citizen@example.com"), eq("Actualizacion de solicitud electoral"),
        eq("Se reviso tu partido politico (ID 17). Estado: APROBADO."));
    verify(notificationRepository).recordAttempt(
        eq(1L), eq(NotificationStatus.ENVIADA), eq(1), org.mockito.ArgumentMatchers.any(), eq(null));
  }

  @Test
  void storesFailedAttemptWithoutThrowingWhenEmailProviderFails() {
    NotificationRequest request = new NotificationRequest(42L, "ELECTION_REVIEW_COMPLETED",
        Map.of("itemType", "PARTY", "itemId", "17", "state", "RECHAZADO", "reason", "Motivo"));
    when(recipientDirectory.findEmailByUserId(42L)).thenReturn("citizen@example.com");
    when(notificationRepository.createPending(
        42L, "citizen@example.com", "PARTY", "17", "ELECTION_REVIEW_COMPLETED"))
        .thenReturn(new NotificationRecordData(
            1L, 42L, "citizen@example.com", "PARTY", "17", "ELECTION_REVIEW_COMPLETED",
            NotificationStatus.PENDIENTE, 0, OffsetDateTime.now(), null, null));
    org.mockito.Mockito.doThrow(new IllegalStateException("SMTP unavailable"))
        .when(emailSender).send(org.mockito.ArgumentMatchers.anyString(),
            org.mockito.ArgumentMatchers.anyString(), org.mockito.ArgumentMatchers.anyString());

    useCase.send(request);

    verify(notificationRepository).recordAttempt(
        eq(1L), eq(NotificationStatus.FALLIDA), eq(1), org.mockito.ArgumentMatchers.any(),
        eq("IllegalStateException"));
  }

  @Test
  void rejectsUnsupportedTemplateBeforeLookingUpRecipient() {
    NotificationRequest request = new NotificationRequest(42L, "UNKNOWN", Map.of());

    assertThrows(IllegalArgumentException.class, () -> useCase.send(request));

    verifyNoInteractions(recipientDirectory, emailSender, notificationRepository);
  }

  @Test
  void doesNotMarkNotificationFailedWhenSuccessLogPersistenceFails() {
    NotificationRequest request = new NotificationRequest(42L, "ELECTION_REVIEW_COMPLETED",
        Map.of("itemType", "PARTY", "itemId", "17", "state", "APROBADO", "reason", ""));
    when(recipientDirectory.findEmailByUserId(42L)).thenReturn("citizen@example.com");
    when(notificationRepository.createPending(
        42L, "citizen@example.com", "PARTY", "17", "ELECTION_REVIEW_COMPLETED"))
        .thenReturn(new NotificationRecordData(
            1L, 42L, "citizen@example.com", "PARTY", "17", "ELECTION_REVIEW_COMPLETED",
            NotificationStatus.PENDIENTE, 0, OffsetDateTime.now(), null, null));
    doThrow(new IllegalStateException("Database unavailable"))
        .when(notificationRepository)
        .recordAttempt(eq(1L), eq(NotificationStatus.ENVIADA), eq(1),
            org.mockito.ArgumentMatchers.any(), eq(null));

    assertThrows(IllegalStateException.class, () -> useCase.send(request));

    verify(emailSender).send(eq("citizen@example.com"), anyString(), anyString());
    verify(notificationRepository, never()).recordAttempt(
        eq(1L), eq(NotificationStatus.FALLIDA), eq(1),
        org.mockito.ArgumentMatchers.any(), anyString());
  }
}

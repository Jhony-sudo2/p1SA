package com.sa.elecciones.notifications;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.sa.elecciones.notifications.application.api.NotificationRequest;
import com.sa.elecciones.notifications.features.sendnotification.application.SendNotificationUseCase;
import com.sa.elecciones.notifications.features.sendnotification.application.port.out.IEmailSender;
import com.sa.elecciones.notifications.features.sendnotification.application.port.out.IRecipientDirectory;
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

  @InjectMocks
  private SendNotificationUseCase useCase;

  @Test
  void resolvesUserEmailAndSendsRenderedMessage() {
    NotificationRequest request = new NotificationRequest(42L, "ELECTION_REVIEW_COMPLETED",
        Map.of("itemType", "PARTY", "itemId", "17", "state", "APROBADO", "reason", ""));
    when(recipientDirectory.findEmailByUserId(42L)).thenReturn("citizen@example.com");

    useCase.send(request);

    verify(emailSender).send(eq("citizen@example.com"), eq("Actualizacion de solicitud electoral"),
        eq("Se reviso tu partido politico (ID 17). Estado: APROBADO."));
  }

  @Test
  void rejectsUnsupportedTemplateBeforeLookingUpRecipient() {
    NotificationRequest request = new NotificationRequest(42L, "UNKNOWN", Map.of());

    assertThrows(IllegalArgumentException.class, () -> useCase.send(request));

    verify(recipientDirectory, never()).findEmailByUserId(42L);
    verify(emailSender, never()).send(anyString(), anyString(), anyString());
  }
}

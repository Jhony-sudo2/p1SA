package com.sa.elecciones.notifications.features.sendnotification.application;

import com.sa.elecciones.notifications.application.api.INotificationService;
import com.sa.elecciones.notifications.application.api.NotificationRequest;
import com.sa.elecciones.notifications.application.model.NotificationContent;
import com.sa.elecciones.notifications.application.model.NotificationRecordData;
import com.sa.elecciones.notifications.application.model.NotificationStatus;
import com.sa.elecciones.notifications.application.port.out.INotificationRepository;
import com.sa.elecciones.notifications.features.sendnotification.application.port.out.IEmailSender;
import com.sa.elecciones.notifications.features.sendnotification.application.port.out.IRecipientDirectory;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class SendNotificationUseCase implements INotificationService {
  private static final Logger LOGGER = LoggerFactory.getLogger(SendNotificationUseCase.class);

  private final IRecipientDirectory recipientDirectory;
  private final IEmailSender emailSender;
  private final INotificationRepository notificationRepository;

  public SendNotificationUseCase(
      IRecipientDirectory recipientDirectory,
      IEmailSender emailSender,
      INotificationRepository notificationRepository) {
    this.recipientDirectory = recipientDirectory;
    this.emailSender = emailSender;
    this.notificationRepository = notificationRepository;
  }

  @Override
  public void send(NotificationRequest request) {
    if (request == null) {
      throw new IllegalArgumentException("Notification request is required");
    }
    if (request.recipientUserId() == null) {
      throw new IllegalArgumentException("Notification recipient user ID is required");
    }
    NotificationContent content = NotificationTemplateRenderer.render(request);
    String recipientEmail = recipientDirectory.findEmailByUserId(request.recipientUserId());
    Map<String, String> parameters = request.parameters();
    String relatedType = parameters.getOrDefault("itemType", request.template());
    String relatedId = parameters.get("itemId");
    if (relatedId == null) {
      relatedId = parameters.get("registrationId");
    }
    if (relatedId == null || relatedId.isBlank()) {
      throw new IllegalArgumentException("Notification transaction identifier is required");
    }
    NotificationRecordData record = notificationRepository.createPending(
        request.recipientUserId(), recipientEmail, relatedType, relatedId, request.template());
    try {
      emailSender.send(recipientEmail, content.subject(), content.body());
    } catch (RuntimeException exception) {
      LOGGER.warn("Notification {} failed with {}", record.id(), exception.getClass().getSimpleName());
      notificationRepository.recordAttempt(
          record.id(),
          NotificationStatus.FALLIDA,
          1,
          OffsetDateTime.now(ZoneOffset.UTC),
          exception.getClass().getSimpleName());
      return;
    }
    notificationRepository.recordAttempt(
        record.id(), NotificationStatus.ENVIADA, 1, OffsetDateTime.now(ZoneOffset.UTC), null);
  }
}

package com.sa.elecciones.notifications.features.sendnotification.application;

import com.sa.elecciones.notifications.application.api.INotificationService;
import com.sa.elecciones.notifications.application.api.NotificationRequest;
import com.sa.elecciones.notifications.application.model.NotificationContent;
import com.sa.elecciones.notifications.features.sendnotification.application.port.out.IEmailSender;
import com.sa.elecciones.notifications.features.sendnotification.application.port.out.IRecipientDirectory;
import org.springframework.stereotype.Service;

@Service
public class SendNotificationUseCase implements INotificationService {
  private final IRecipientDirectory recipientDirectory;
  private final IEmailSender emailSender;

  public SendNotificationUseCase(IRecipientDirectory recipientDirectory, IEmailSender emailSender) {
    this.recipientDirectory = recipientDirectory;
    this.emailSender = emailSender;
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
    emailSender.send(recipientEmail, content.subject(), content.body());
  }
}

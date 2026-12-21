package com.sa.elecciones.notifications.application.port.out;

import com.sa.elecciones.notifications.application.model.NotificationLogPage;
import com.sa.elecciones.notifications.application.model.NotificationRecordData;
import com.sa.elecciones.notifications.application.model.NotificationStatus;
import java.time.OffsetDateTime;

public interface INotificationRepository {
  NotificationRecordData createPending(
      Long recipientUserId,
      String recipientEmail,
      String relatedType,
      String relatedId,
      String template);

  NotificationRecordData recordAttempt(
      Long notificationId,
      NotificationStatus status,
      int attempts,
      OffsetDateTime attemptedAt,
      String failureSummary);

  NotificationLogPage search(NotificationStatus status, String recipientEmail, int page, int size);
}

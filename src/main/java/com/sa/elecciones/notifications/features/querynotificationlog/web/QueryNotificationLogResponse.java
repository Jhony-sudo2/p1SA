package com.sa.elecciones.notifications.features.querynotificationlog.web;

import com.sa.elecciones.notifications.application.model.NotificationStatus;
import java.time.OffsetDateTime;
import java.util.List;

public record QueryNotificationLogResponse(
    List<NotificationData> content, int page, int size, long totalElements) {
  public record NotificationData(
      Long id,
      Long recipientUserId,
      String recipientEmail,
      String relatedType,
      String relatedId,
      String template,
      NotificationStatus status,
      int attempts,
      OffsetDateTime createdAt,
      OffsetDateTime lastAttemptAt,
      String failureSummary) {}
}

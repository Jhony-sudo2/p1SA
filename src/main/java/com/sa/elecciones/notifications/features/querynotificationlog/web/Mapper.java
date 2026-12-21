package com.sa.elecciones.notifications.features.querynotificationlog.web;

import com.sa.elecciones.notifications.application.model.NotificationRecordData;
import com.sa.elecciones.notifications.features.querynotificationlog.application.QueryNotificationLogQuery;
import com.sa.elecciones.notifications.features.querynotificationlog.application.QueryNotificationLogResult;
import java.util.List;

public final class Mapper {
  private Mapper() {}

  public static QueryNotificationLogQuery toQuery(QueryNotificationLogRequest request) {
    return new QueryNotificationLogQuery(
        request.status(), request.recipientEmail(), request.page(), request.size());
  }

  public static QueryNotificationLogResponse toResponse(QueryNotificationLogResult result) {
    List<QueryNotificationLogResponse.NotificationData> content = result.notifications().content().stream()
        .map(Mapper::toNotificationData)
        .toList();
    return new QueryNotificationLogResponse(
        content,
        result.notifications().page(),
        result.notifications().size(),
        result.notifications().totalElements());
  }

  private static QueryNotificationLogResponse.NotificationData toNotificationData(
      NotificationRecordData notification) {
    return new QueryNotificationLogResponse.NotificationData(
        notification.id(),
        notification.recipientUserId(),
        notification.recipientEmail(),
        notification.relatedType(),
        notification.relatedId(),
        notification.template(),
        notification.status(),
        notification.attempts(),
        notification.createdAt(),
        notification.lastAttemptAt(),
        notification.failureSummary());
  }
}

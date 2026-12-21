package com.sa.elecciones.notifications.application.model;

import java.util.List;

public record NotificationLogPage(List<NotificationRecordData> content, int page, int size, long totalElements) {
  public NotificationLogPage {
    content = List.copyOf(content);
  }
}

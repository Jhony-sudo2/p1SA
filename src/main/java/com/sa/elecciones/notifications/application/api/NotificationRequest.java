package com.sa.elecciones.notifications.application.api;

import java.util.Map;

public record NotificationRequest(
    Long recipientUserId, String template, Map<String, String> parameters) {
  public NotificationRequest {
    parameters = Map.copyOf(parameters);
  }
}

package com.sa.elecciones.notifications.features.sendnotification.application;

import com.sa.elecciones.notifications.application.api.NotificationRequest;
import com.sa.elecciones.notifications.application.model.NotificationContent;
import java.util.Map;

public final class NotificationTemplateRenderer {
  private static final String ELECTION_REVIEW_COMPLETED = "ELECTION_REVIEW_COMPLETED";
  private static final String ELECTORAL_REGISTRATION_CONFIRMED = "ELECTORAL_REGISTRATION_CONFIRMED";

  private NotificationTemplateRenderer() {}

  public static NotificationContent render(NotificationRequest request) {
    if (request == null) {
      throw new IllegalArgumentException("Notification request is required");
    }
    if (ELECTION_REVIEW_COMPLETED.equals(request.template())) {
      return renderReview(request.parameters());
    }
    if (ELECTORAL_REGISTRATION_CONFIRMED.equals(request.template())) {
      return renderRegistration(request.parameters());
    }
    if (request.template() == null || request.template().isBlank()) {
      throw new IllegalArgumentException("Unsupported notification template: " + request.template());
    }
    throw new IllegalArgumentException("Unsupported notification template: " + request.template());
  }

  private static NotificationContent renderReview(Map<String, String> parameters) {
    String itemType = requiredParameter(parameters, "itemType");
    String itemId = requiredParameter(parameters, "itemId");
    String state = requiredParameter(parameters, "state");
    String reason = parameters.getOrDefault("reason", "");
    String itemLabel = switch (itemType) {
      case "PARTY" -> "partido politico";
      case "CANDIDACY" -> "candidatura";
      default -> "solicitud electoral";
    };
    String subject = "Actualizacion de solicitud electoral";
    String body = "Se reviso tu " + itemLabel + " (ID " + itemId + "). Estado: " + state + ".";
    if (!reason.isBlank()) {
      body = body + System.lineSeparator() + "Motivo: " + reason;
    }
    return new NotificationContent(subject, body);
  }

  private static NotificationContent renderRegistration(Map<String, String> parameters) {
    String electionId = requiredParameter(parameters, "electionId");
    String pollingStationCode = requiredParameter(parameters, "pollingStationCode");
    String electoralTableCode = requiredParameter(parameters, "electoralTableCode");
    String registeredAt = requiredParameter(parameters, "registeredAt");
    String subject = "Confirmación de empadronamiento electoral";
    String body = "Tu empadronamiento para la elección " + electionId + " fue confirmado."
        + System.lineSeparator() + "Centro: " + pollingStationCode
        + System.lineSeparator() + "Mesa: " + electoralTableCode
        + System.lineSeparator() + "Fecha de asignación: " + registeredAt;
    return new NotificationContent(subject, body);
  }

  private static String requiredParameter(Map<String, String> parameters, String name) {
    String value = parameters.get(name);
    if (value == null || value.isBlank()) {
      throw new IllegalArgumentException("Notification parameter is required: " + name);
    }
    return value;
  }
}

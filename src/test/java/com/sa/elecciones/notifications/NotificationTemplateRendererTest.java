package com.sa.elecciones.notifications;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.sa.elecciones.notifications.application.api.NotificationRequest;
import com.sa.elecciones.notifications.application.model.NotificationContent;
import com.sa.elecciones.notifications.features.sendnotification.application.NotificationTemplateRenderer;
import java.util.Map;
import org.junit.jupiter.api.Test;

class NotificationTemplateRendererTest {
  @Test
  void rendersPartyReviewWithReason() {
    NotificationRequest request = new NotificationRequest(42L, "ELECTION_REVIEW_COMPLETED",
        Map.of("itemType", "PARTY", "itemId", "17", "state", "OBSERVADO",
            "reason", "Falta un documento"));

    NotificationContent content = NotificationTemplateRenderer.render(request);

    assertEquals("Actualizacion de solicitud electoral", content.subject());
    assertEquals("Se reviso tu partido politico (ID 17). Estado: OBSERVADO."
        + System.lineSeparator() + "Motivo: Falta un documento", content.body());
  }

  @Test
  void rendersCandidacyReviewWithoutReason() {
    NotificationRequest request = new NotificationRequest(42L, "ELECTION_REVIEW_COMPLETED",
        Map.of("itemType", "CANDIDACY", "itemId", "24", "state", "APROBADO", "reason", ""));

    NotificationContent content = NotificationTemplateRenderer.render(request);

    assertEquals("Se reviso tu candidatura (ID 24). Estado: APROBADO.", content.body());
  }

  @Test
  void rendersElectoralRegistrationConfirmationWithoutVoteInformation() {
    NotificationRequest request = new NotificationRequest(42L, "ELECTORAL_REGISTRATION_CONFIRMED",
        Map.of("registrationId", "11", "electionId", "7", "municipalityCode", "101",
            "pollingStationCode", "CENTRO-01", "electoralTableCode", "MESA-02",
            "registeredAt", "2027-03-15T00:00-06:00"));

    NotificationContent content = NotificationTemplateRenderer.render(request);

    assertEquals("Confirmación de empadronamiento electoral", content.subject());
    assertEquals("Tu empadronamiento para la elección 7 fue confirmado."
        + System.lineSeparator() + "Centro: CENTRO-01"
        + System.lineSeparator() + "Mesa: MESA-02"
        + System.lineSeparator() + "Fecha de asignación: 2027-03-15T00:00-06:00", content.body());
  }

  @Test
  void rejectsUnsupportedTemplate() {
    NotificationRequest request = new NotificationRequest(42L, "UNKNOWN", Map.of());

    assertThrows(IllegalArgumentException.class, () -> NotificationTemplateRenderer.render(request));
  }

  @Test
  void rejectsMissingRequiredTemplateParameter() {
    NotificationRequest request = new NotificationRequest(42L, "ELECTION_REVIEW_COMPLETED",
        Map.of("itemType", "PARTY", "itemId", "17"));

    assertThrows(IllegalArgumentException.class, () -> NotificationTemplateRenderer.render(request));
  }
}

package com.sa.elecciones.notifications.application.model;

import java.time.OffsetDateTime;

public record NotificationRecordData(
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

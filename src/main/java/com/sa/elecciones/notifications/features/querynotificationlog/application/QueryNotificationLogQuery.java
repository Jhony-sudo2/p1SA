package com.sa.elecciones.notifications.features.querynotificationlog.application;

import com.sa.elecciones.notifications.application.model.NotificationStatus;

public record QueryNotificationLogQuery(
    NotificationStatus status, String recipientEmail, int page, int size) {}

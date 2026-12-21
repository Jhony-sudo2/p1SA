package com.sa.elecciones.notifications.features.querynotificationlog.web;

import com.sa.elecciones.notifications.application.model.NotificationStatus;

public record QueryNotificationLogRequest(
    NotificationStatus status, String recipientEmail, int page, int size) {}

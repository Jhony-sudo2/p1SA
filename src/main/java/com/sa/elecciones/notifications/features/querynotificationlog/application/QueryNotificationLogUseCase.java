package com.sa.elecciones.notifications.features.querynotificationlog.application;

import com.sa.elecciones.notifications.application.model.NotificationLogPage;
import com.sa.elecciones.notifications.application.port.out.INotificationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class QueryNotificationLogUseCase {
  private static final int MAX_PAGE_SIZE = 100;

  private final INotificationRepository notificationRepository;

  public QueryNotificationLogUseCase(INotificationRepository notificationRepository) {
    this.notificationRepository = notificationRepository;
  }

  @Transactional(readOnly = true)
  public QueryNotificationLogResult execute(QueryNotificationLogQuery query) {
    if (query.page() < 0) {
      throw new IllegalArgumentException("Page must not be negative");
    }
    if (query.size() < 1 || query.size() > MAX_PAGE_SIZE) {
      throw new IllegalArgumentException("Page size must be between 1 and 100");
    }
    String recipientEmail = query.recipientEmail() == null || query.recipientEmail().isBlank()
        ? null
        : query.recipientEmail().trim();
    NotificationLogPage notifications = notificationRepository.search(
        query.status(), recipientEmail, query.page(), query.size());
    return new QueryNotificationLogResult(notifications);
  }
}

package com.sa.elecciones.notifications.infrastructure.persistence;

import com.sa.elecciones.notifications.application.model.NotificationLogPage;
import com.sa.elecciones.notifications.application.model.NotificationRecordData;
import com.sa.elecciones.notifications.application.model.NotificationStatus;
import com.sa.elecciones.notifications.application.port.out.INotificationRepository;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Repository
public class NotificationPersistenceAdapter implements INotificationRepository {
  private final NotificationJpaRepository repository;

  public NotificationPersistenceAdapter(NotificationJpaRepository repository) {
    this.repository = repository;
  }

  @Override
  @Transactional(propagation = Propagation.REQUIRES_NEW)
  public NotificationRecordData createPending(
      Long recipientUserId,
      String recipientEmail,
      String relatedType,
      String relatedId,
      String template) {
    NotificationEntity entity = new NotificationEntity();
    entity.setRecipientUserId(recipientUserId);
    entity.setRecipientEmail(recipientEmail);
    entity.setRelatedType(relatedType);
    entity.setRelatedId(relatedId);
    entity.setTemplate(template);
    entity.setStatus(NotificationStatus.PENDIENTE);
    entity.setAttempts(0);
    entity.setCreatedAt(OffsetDateTime.now(ZoneOffset.UTC));
    return toData(repository.saveAndFlush(entity));
  }

  @Override
  @Transactional(propagation = Propagation.REQUIRES_NEW)
  public NotificationRecordData recordAttempt(
      Long notificationId,
      NotificationStatus status,
      int attempts,
      OffsetDateTime attemptedAt,
      String failureSummary) {
    NotificationEntity entity = repository.findById(notificationId)
        .orElseThrow(() -> new IllegalStateException("Notification record was not found"));
    entity.setStatus(status);
    entity.setAttempts(attempts);
    entity.setLastAttemptAt(attemptedAt);
    entity.setFailureSummary(failureSummary);
    return toData(repository.saveAndFlush(entity));
  }

  @Override
  @Transactional(readOnly = true)
  public NotificationLogPage search(
      NotificationStatus status, String recipientEmail, int page, int size) {
    PageRequest pageRequest = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"));
    Page<NotificationEntity> notifications = repository.search(status, recipientEmail, pageRequest);
    List<NotificationRecordData> content = notifications.getContent().stream()
        .map(this::toData)
        .toList();
    return new NotificationLogPage(content, page, size, notifications.getTotalElements());
  }

  private NotificationRecordData toData(NotificationEntity entity) {
    return new NotificationRecordData(
        entity.getId(),
        entity.getRecipientUserId(),
        entity.getRecipientEmail(),
        entity.getRelatedType(),
        entity.getRelatedId(),
        entity.getTemplate(),
        entity.getStatus(),
        entity.getAttempts(),
        entity.getCreatedAt(),
        entity.getLastAttemptAt(),
        entity.getFailureSummary());
  }
}

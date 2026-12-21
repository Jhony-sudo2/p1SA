package com.sa.elecciones.notifications.infrastructure.persistence;

import com.sa.elecciones.notifications.application.model.NotificationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface NotificationJpaRepository extends JpaRepository<NotificationEntity, Long> {
  @Query("""
      SELECT notification
      FROM NotificationEntity notification
      WHERE (:status IS NULL OR notification.status = :status)
        AND (:recipientEmail IS NULL
             OR LOWER(notification.recipientEmail) = LOWER(CAST(:recipientEmail AS string)))
      """)
  Page<NotificationEntity> search(
      @Param("status") NotificationStatus status,
      @Param("recipientEmail") String recipientEmail,
      Pageable pageable);
}

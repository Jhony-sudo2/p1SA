package com.sa.elecciones.elections.infrastructure.notifications;

import com.sa.elecciones.elections.application.model.ReviewCompleted;
import com.sa.elecciones.elections.application.port.out.IFileStorage;
import com.sa.elecciones.elections.domain.PoliticalState;
import com.sa.elecciones.notifications.application.api.INotificationService;
import com.sa.elecciones.notifications.application.api.NotificationRequest;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class ReviewNotificationListener {
  private static final Logger LOGGER = LoggerFactory.getLogger(ReviewNotificationListener.class);
  private final ObjectProvider<INotificationService> notificationServiceProvider;
  private final IFileStorage fileStorage;

  public ReviewNotificationListener(ObjectProvider<INotificationService> notificationServiceProvider,
      IFileStorage fileStorage) {
    this.notificationServiceProvider = notificationServiceProvider;
    this.fileStorage = fileStorage;
  }

  @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
  public void afterReview(ReviewCompletionEvent event) {
    ReviewCompleted review = event.reviewCompleted();
    if (review.state() == PoliticalState.APROBADO && review.publicMediaFileId() != null) {
      try {
        fileStorage.makePublic(review.publicMediaFileId());
      } catch (RuntimeException exception) {
        LOGGER.error("Could not publish approved media for {} {}", review.itemType(), review.itemId(), exception);
      }
    }
    INotificationService notificationService = notificationServiceProvider.getIfAvailable();
    if (notificationService == null) {
      LOGGER.warn("Notification module is not available; skipped review notification for {} {}",
          review.itemType(), review.itemId());
      return;
    }
    try {
      notificationService.send(new NotificationRequest(review.recipientUserId(), "ELECTION_REVIEW_COMPLETED",
          Map.of("itemType", review.itemType(), "itemId", String.valueOf(review.itemId()),
              "state", review.state().name(), "reason", review.reason() == null ? "" : review.reason())));
    } catch (RuntimeException exception) {
      LOGGER.error("Review notification failed for {} {}", review.itemType(), review.itemId(), exception);
    }
  }
}

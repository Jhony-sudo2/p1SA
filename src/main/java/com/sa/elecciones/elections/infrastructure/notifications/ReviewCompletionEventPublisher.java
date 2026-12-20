package com.sa.elecciones.elections.infrastructure.notifications;

import com.sa.elecciones.elections.application.model.ReviewCompleted;
import com.sa.elecciones.elections.application.port.out.IReviewCompletionPort;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
public class ReviewCompletionEventPublisher implements IReviewCompletionPort {
  private final ApplicationEventPublisher eventPublisher;

  public ReviewCompletionEventPublisher(ApplicationEventPublisher eventPublisher) {
    this.eventPublisher = eventPublisher;
  }

  @Override
  public void publish(ReviewCompleted reviewCompleted) {
    eventPublisher.publishEvent(new ReviewCompletionEvent(reviewCompleted));
  }
}

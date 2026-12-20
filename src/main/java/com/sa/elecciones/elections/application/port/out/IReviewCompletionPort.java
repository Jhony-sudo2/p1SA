package com.sa.elecciones.elections.application.port.out;

import com.sa.elecciones.elections.application.model.ReviewCompleted;

public interface IReviewCompletionPort {
  void publish(ReviewCompleted reviewCompleted);
}

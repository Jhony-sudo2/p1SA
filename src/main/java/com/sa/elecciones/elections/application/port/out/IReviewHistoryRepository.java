package com.sa.elecciones.elections.application.port.out;

import com.sa.elecciones.elections.application.model.ReviewHistoryData;

public interface IReviewHistoryRepository {
  ReviewHistoryData saveReviewHistory(ReviewHistoryData history);
}

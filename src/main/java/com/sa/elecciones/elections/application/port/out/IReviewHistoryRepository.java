package com.sa.elecciones.elections.application.port.out;

import com.sa.elecciones.elections.application.model.ReviewHistoryData;
import java.util.List;

public interface IReviewHistoryRepository {
  List<ReviewHistoryData> findReviewHistoryByPartyId(Long partyId);

  List<ReviewHistoryData> findReviewHistoryByCandidacyId(Long candidacyId);

  ReviewHistoryData saveReviewHistory(ReviewHistoryData history);
}

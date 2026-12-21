package com.sa.elecciones.elections.features.trackparty.application.port.out;

import com.sa.elecciones.elections.application.model.ReviewHistoryData;
import java.util.List;

public interface ITrackPartyRepository {
  List<ReviewHistoryData> findReviewHistoryByPartyId(Long partyId);
}

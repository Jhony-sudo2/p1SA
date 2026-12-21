package com.sa.elecciones.elections.features.trackcandidacy.application.port.out;

import com.sa.elecciones.elections.application.model.ReviewHistoryData;
import java.util.List;

public interface ITrackCandidacyRepository {
  List<ReviewHistoryData> findReviewHistoryByCandidacyId(Long candidacyId);
}

package com.sa.elecciones.elections.features.trackcandidacy.application;

import com.sa.elecciones.elections.application.model.CandidacyTrackingData;
import com.sa.elecciones.elections.application.port.out.ICandidacyRepository;
import com.sa.elecciones.elections.features.trackcandidacy.application.port.out.ITrackCandidacyRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TrackCandidacyUseCase {
  private final ICandidacyRepository candidacyRepository;
  private final ITrackCandidacyRepository historyRepository;

  public TrackCandidacyUseCase(ICandidacyRepository candidacyRepository,
      ITrackCandidacyRepository historyRepository) {
    this.candidacyRepository = candidacyRepository;
    this.historyRepository = historyRepository;
  }

  @Transactional(readOnly = true)
  public TrackCandidacyResult execute(Long representativeId) {
    List<CandidacyTrackingData> candidacies = candidacyRepository.findCandidaciesByOwner(representativeId).stream()
        .map(candidacy -> new CandidacyTrackingData(candidacy,
            historyRepository.findReviewHistoryByCandidacyId(candidacy.id())))
        .toList();
    return new TrackCandidacyResult(candidacies);
  }
}

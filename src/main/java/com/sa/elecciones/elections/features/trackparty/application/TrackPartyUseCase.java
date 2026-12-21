package com.sa.elecciones.elections.features.trackparty.application;

import com.sa.elecciones.elections.application.model.PartyTrackingData;
import com.sa.elecciones.elections.application.port.out.IPartyRepository;
import com.sa.elecciones.elections.features.trackparty.application.port.out.ITrackPartyRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TrackPartyUseCase {
  private final IPartyRepository partyRepository;
  private final ITrackPartyRepository historyRepository;

  public TrackPartyUseCase(IPartyRepository partyRepository, ITrackPartyRepository historyRepository) {
    this.partyRepository = partyRepository;
    this.historyRepository = historyRepository;
  }

  @Transactional(readOnly = true)
  public TrackPartyResult execute(Long representativeId) {
    List<PartyTrackingData> parties = partyRepository.findPartiesByOwner(representativeId).stream()
        .map(party -> new PartyTrackingData(party, historyRepository.findReviewHistoryByPartyId(party.id())))
        .toList();
    return new TrackPartyResult(parties);
  }
}

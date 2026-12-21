package com.sa.elecciones.elections.application.port.out;

import com.sa.elecciones.elections.application.model.CandidacyData;
import com.sa.elecciones.elections.domain.PublicOffice;
import java.util.List;
import java.util.Optional;

public interface ICandidacyRepository {
  Optional<CandidacyData> findCandidacyById(Long id);

  List<CandidacyData> findCandidaciesByOwner(Long userId);

  boolean existsActiveCandidate(Long electionId, String cui, Long excludingId);

  boolean existsActiveOffice(
      Long electionId, Long partyId, PublicOffice office, String municipalityCode, Long excludingId);

  CandidacyData saveCandidacy(CandidacyData candidacy);
}

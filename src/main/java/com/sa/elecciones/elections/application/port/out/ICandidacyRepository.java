package com.sa.elecciones.elections.application.port.out;

import com.sa.elecciones.elections.application.model.CandidacyData;
import com.sa.elecciones.elections.domain.PublicOffice;
import java.util.List;
import java.util.Optional;

public interface ICandidacyRepository {
  Optional<CandidacyData> findCandidacyById(Long id);

  List<CandidacyData> findCandidaciesByOwner(Long userId);

  List<CandidacyData> findCandidaciesByElectionCode(String electionCode);

  List<CandidacyData> findAllCandidacies();

  boolean existsActiveCandidate(Long electionId, String cui, Long excludingId);

  boolean existsActiveOffice(
      Long electionId, Long partyId, PublicOffice office, String municipalityCode, Long excludingId);

  boolean hasApprovedOffice(Long electionId, PublicOffice office, String municipalityCode);

  boolean hasActiveOffice(Long electionId, PublicOffice office, String municipalityCode);

  boolean hasApprovedPresidency(Long electionId);

  CandidacyData saveCandidacy(CandidacyData candidacy);
}

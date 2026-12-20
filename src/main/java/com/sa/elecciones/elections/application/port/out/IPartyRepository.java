package com.sa.elecciones.elections.application.port.out;

import com.sa.elecciones.elections.application.model.PartyData;
import java.util.List;
import java.util.Optional;

public interface IPartyRepository {
  Optional<PartyData> findPartyById(Long id);

  List<PartyData> findPartiesByOwner(Long userId);

  List<PartyData> findPartiesByElectionCode(String electionCode);

  List<PartyData> findAllParties();

  boolean existsActiveName(String electionCode, String name, Long excludingId);

  boolean existsActiveAcronym(String electionCode, String acronym, Long excludingId);

  boolean existsActiveRepresentative(String electionCode, Long userId, Long excludingId);

  PartyData saveParty(PartyData party);

  void deletePartyById(Long id);
}

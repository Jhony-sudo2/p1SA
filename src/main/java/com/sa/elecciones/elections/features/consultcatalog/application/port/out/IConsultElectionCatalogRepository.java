package com.sa.elecciones.elections.features.consultcatalog.application.port.out;

import com.sa.elecciones.elections.application.model.CandidacyData;
import com.sa.elecciones.elections.application.model.PartyData;
import java.util.List;

public interface IConsultElectionCatalogRepository {
  List<PartyData> findPartiesByElectionCode(String electionCode);

  List<CandidacyData> findCandidaciesByElectionCode(String electionCode);
}

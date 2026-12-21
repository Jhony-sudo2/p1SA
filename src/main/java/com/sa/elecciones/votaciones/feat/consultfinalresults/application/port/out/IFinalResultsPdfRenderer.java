package com.sa.elecciones.votaciones.feat.consultfinalresults.application.port.out;

import com.sa.elecciones.votaciones.application.model.PublishedElectionResultsData;

public interface IFinalResultsPdfRenderer {
  byte[] render(PublishedElectionResultsData results);
}

package com.sa.elecciones.votaciones.feat.consultregistration.application;

import com.sa.elecciones.elections.application.model.ElectionData;
import com.sa.elecciones.elections.application.model.ElectoralTableData;
import com.sa.elecciones.elections.application.model.PollingStationData;
import com.sa.elecciones.votaciones.application.model.RegisterElectoralData;

public record ConsultRegistrationResult(
    RegisterElectoralData registration,
    ElectionData election,
    PollingStationData station,
    ElectoralTableData table) {}

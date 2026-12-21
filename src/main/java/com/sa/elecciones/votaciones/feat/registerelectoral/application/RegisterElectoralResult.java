package com.sa.elecciones.votaciones.feat.registerelectoral.application;

import java.time.LocalDate;

public record RegisterElectoralResult(
    Long id,
    String cui,
    String name,
    String lastName,
    LocalDate birthDate,
    String municipalityCode,
    LocalDate registeredAt,
    Long electionId,
    Long assignedTableId,
    Long assignedPollingStationId
    
) {
    
}

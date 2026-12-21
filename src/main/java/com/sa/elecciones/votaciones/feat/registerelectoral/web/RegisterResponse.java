package com.sa.elecciones.votaciones.feat.registerelectoral.web;

import java.time.LocalDate;

public record RegisterResponse(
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

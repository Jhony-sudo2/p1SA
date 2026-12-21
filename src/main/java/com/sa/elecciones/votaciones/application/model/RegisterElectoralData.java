package com.sa.elecciones.votaciones.application.model;
/*Los mismos que electoral registration jpa entity  */
public record RegisterElectoralData(
    Long id,
    Long electionId,
    Long userId,
    Long electoralTableId,
    String departmentCode,
    String municipalityCode,
    boolean enabledAtRegistration,
    java.time.OffsetDateTime registeredAt
) {
    
}

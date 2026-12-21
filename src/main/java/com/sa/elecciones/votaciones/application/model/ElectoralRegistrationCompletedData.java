package com.sa.elecciones.votaciones.application.model;

import java.time.OffsetDateTime;

public record ElectoralRegistrationCompletedData(
    Long registrationId,
    Long electionId,
    Long recipientUserId,
    String municipalityCode,
    String pollingStationCode,
    String electoralTableCode,
    OffsetDateTime registeredAt) {}

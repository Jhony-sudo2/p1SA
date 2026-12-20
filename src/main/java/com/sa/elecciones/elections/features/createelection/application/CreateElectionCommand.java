package com.sa.elecciones.elections.features.createelection.application;

import java.time.OffsetDateTime;

public record CreateElectionCommand(String code, String name,
    OffsetDateTime partyRegistrationDeadline, OffsetDateTime candidacyRegistrationDeadline,
    OffsetDateTime voterRegistrationDeadline, OffsetDateTime startDate, OffsetDateTime endDate,
    OffsetDateTime evaluationDate) {}

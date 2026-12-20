package com.sa.elecciones.elections.features.changeelectionstate.web;

import java.time.OffsetDateTime;

public record ChangeElectionStateResponse(Long id, String code, String name,
    OffsetDateTime partyRegistrationDeadline, OffsetDateTime candidacyRegistrationDeadline,
    OffsetDateTime voterRegistrationDeadline, OffsetDateTime startDate, OffsetDateTime endDate,
    String state, OffsetDateTime createdAt, OffsetDateTime updatedAt) {}

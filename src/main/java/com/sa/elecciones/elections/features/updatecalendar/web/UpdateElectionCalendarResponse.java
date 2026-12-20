package com.sa.elecciones.elections.features.updatecalendar.web;

import java.time.OffsetDateTime;

public record UpdateElectionCalendarResponse(Long id, String code, String name,
    OffsetDateTime partyRegistrationDeadline, OffsetDateTime candidacyRegistrationDeadline,
    OffsetDateTime voterRegistrationDeadline, OffsetDateTime startDate, OffsetDateTime endDate,
    String state, OffsetDateTime createdAt, OffsetDateTime updatedAt) {}

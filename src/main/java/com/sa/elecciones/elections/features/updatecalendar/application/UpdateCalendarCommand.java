package com.sa.elecciones.elections.features.updatecalendar.application;

import java.time.OffsetDateTime;

public record UpdateCalendarCommand(OffsetDateTime partyRegistrationDeadline,
    OffsetDateTime candidacyRegistrationDeadline, OffsetDateTime voterRegistrationDeadline,
    OffsetDateTime startDate, OffsetDateTime endDate, OffsetDateTime evaluationDate) {}

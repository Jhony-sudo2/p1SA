package com.sa.elecciones.elections.application.model;

import com.sa.elecciones.elections.domain.ElectionState;
import java.time.OffsetDateTime;

public record ElectionData(
    Long id,
    String code,
    String name,
    OffsetDateTime partyRegistrationDeadline,
    OffsetDateTime candidacyRegistrationDeadline,
    OffsetDateTime voterRegistrationDeadline,
    OffsetDateTime startDate,
    OffsetDateTime endDate,
    OffsetDateTime createdAt,
    OffsetDateTime updatedAt,
    ElectionState state) {}

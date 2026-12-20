package com.sa.elecciones.elections.domain;

import java.time.OffsetDateTime;

public record Election(Long id, String code, String name,
    OffsetDateTime partyRegistrationDeadline, OffsetDateTime candidacyRegistrationDeadline,
    OffsetDateTime voterRegistrationDeadline, OffsetDateTime startDate, OffsetDateTime endDate,
    OffsetDateTime createdAt, OffsetDateTime updatedAt, ElectionState state) {
  public static void validateCalendar(OffsetDateTime evaluationDate, OffsetDateTime partyDeadline,
      OffsetDateTime candidacyDeadline, OffsetDateTime voterDeadline,
      OffsetDateTime startDate, OffsetDateTime endDate) {
    if (evaluationDate == null || partyDeadline == null || candidacyDeadline == null || voterDeadline == null
        || startDate == null || endDate == null) {
      throw new IllegalArgumentException("Evaluation date and all election dates are required");
    }
    if (!evaluationDate.isBefore(partyDeadline)
        || !partyDeadline.isBefore(candidacyDeadline)
        || !candidacyDeadline.isBefore(voterDeadline)
        || voterDeadline.isAfter(startDate)
        || !startDate.isBefore(endDate)) {
      throw new IllegalArgumentException("Election dates are not in a valid order");
    }
  }
}

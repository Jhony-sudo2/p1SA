package com.sa.elecciones.elections.features.changeelectionstate.application;

import java.time.OffsetDateTime;

public record ChangeElectionStateCommand(String electionCode, Long actorUserId,
    OffsetDateTime evaluationDate) {}

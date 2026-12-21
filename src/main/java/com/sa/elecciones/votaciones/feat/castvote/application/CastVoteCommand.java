package com.sa.elecciones.votaciones.feat.castvote.application;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public record CastVoteCommand(
    Long electionId,
    Long userId,
    OffsetDateTime evaluationDate,
    List<VoteSelectionCommand> selections) {
  public CastVoteCommand {
    selections = selections == null
        ? List.of()
        : Collections.unmodifiableList(new ArrayList<>(selections));
  }
}

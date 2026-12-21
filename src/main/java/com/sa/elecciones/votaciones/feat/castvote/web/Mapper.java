package com.sa.elecciones.votaciones.feat.castvote.web;

import com.sa.elecciones.votaciones.feat.castvote.application.CastVoteCommand;
import com.sa.elecciones.votaciones.feat.castvote.application.CastVoteResult;
import com.sa.elecciones.votaciones.feat.castvote.application.VoteSelectionCommand;

public final class Mapper {
  private Mapper() {}

  public static CastVoteCommand toCommand(
      Long electionId, Long userId, CastVoteRequest request) {
    return new CastVoteCommand(
        electionId,
        userId,
        request.evaluationDate(),
        request.selections().stream()
            .map(selection -> new VoteSelectionCommand(
                selection.publicOffice(), selection.candidacyId(), selection.blank()))
            .toList());
  }

  public static CastVoteResponse toResponse(CastVoteResult result) {
    return new CastVoteResponse(result.electionId(), result.acceptedAt(), result.accepted());
  }
}

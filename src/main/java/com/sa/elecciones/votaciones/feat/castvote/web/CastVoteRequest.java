package com.sa.elecciones.votaciones.feat.castvote.web;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.time.OffsetDateTime;
import java.util.List;

public record CastVoteRequest(
    @NotNull OffsetDateTime evaluationDate,
    @NotEmpty List<@NotNull @Valid SelectionRequest> selections) {
  public record SelectionRequest(
      @NotBlank String publicOffice,
      Long candidacyId,
      @NotNull Boolean blank) {}
}

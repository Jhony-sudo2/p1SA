package com.sa.elecciones.votaciones.application.model;

import com.sa.elecciones.elections.domain.PublicOffice;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public record ElectionResultData(
    Long id,
    Long electionId,
    PublicOffice publicOffice,
    String scope,
    String scopeCode,
    long blankVotes,
    BigDecimal blankPercentage,
    long totalVotes,
    String publicationState,
    OffsetDateTime calculatedAt,
    OffsetDateTime publishedAt,
    List<ElectionResultDetailData> details) {

  public ElectionResultData {
    details = details == null ? List.of() : List.copyOf(details);
  }
}

package com.sa.elecciones.elections.features.reviewparty.application;

import com.sa.elecciones.elections.application.exception.ElectionConflictException;
import com.sa.elecciones.elections.application.exception.ElectionNotFoundException;
import com.sa.elecciones.elections.application.model.PartyData;
import com.sa.elecciones.elections.application.model.ReviewCompleted;
import com.sa.elecciones.elections.application.model.ReviewHistoryData;
import com.sa.elecciones.elections.application.port.out.IElectionRepository;
import com.sa.elecciones.elections.application.port.out.IPartyRepository;
import com.sa.elecciones.elections.application.port.out.IReviewCompletionPort;
import com.sa.elecciones.elections.application.port.out.IReviewHistoryRepository;
import com.sa.elecciones.elections.domain.ElectionState;
import com.sa.elecciones.elections.domain.PoliticalState;
import com.sa.elecciones.elections.domain.ReviewDecision;
import java.time.OffsetDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReviewPartyUseCase {
  private final IPartyRepository partyRepository;
  private final IElectionRepository electionRepository;
  private final IReviewHistoryRepository historyRepository;
  private final IReviewCompletionPort reviewCompletionPort;

  public ReviewPartyUseCase(IPartyRepository partyRepository, IElectionRepository electionRepository,
      IReviewHistoryRepository historyRepository, IReviewCompletionPort reviewCompletionPort) {
    this.partyRepository = partyRepository;
    this.electionRepository = electionRepository;
    this.historyRepository = historyRepository;
    this.reviewCompletionPort = reviewCompletionPort;
  }

  @Transactional
  public ReviewPartyResult execute(ReviewPartyCommand command) {
    if (command.evaluationDate() == null) {
      throw new IllegalArgumentException("Evaluation date is required");
    }
    PartyData party = partyRepository.findPartyById(command.partyId())
        .orElseThrow(() -> new ElectionNotFoundException("Party not found"));
    ElectionState electionState = electionRepository.findElectionById(party.electionId())
        .orElseThrow(() -> new ElectionNotFoundException("Election not found")).state();
    if (electionState != ElectionState.CONFIGURACION || party.state() != PoliticalState.PENDIENTE) {
      throw new ElectionConflictException("Only pending requests in CONFIGURACION can be reviewed");
    }
    if (command.decision() == null) {
      throw new IllegalArgumentException("Review decision is required");
    }
    if ((command.decision() == ReviewDecision.OBSERVAR || command.decision() == ReviewDecision.RECHAZAR)
        && (command.reason() == null || command.reason().isBlank())) {
      throw new IllegalArgumentException("A reason is required to observe or reject a request");
    }
    PoliticalState next = switch (command.decision()) {
      case APROBAR -> PoliticalState.APROBADO;
      case OBSERVAR -> PoliticalState.OBSERVADO;
      case RECHAZAR -> PoliticalState.RECHAZADO;
    };
    OffsetDateTime evaluationDate = command.evaluationDate();
    PartyData updated = new PartyData(party.id(), party.electionId(), party.electionCode(), party.code(),
        party.createdByUserId(), party.name(), party.acronym(), party.logoFileId(),
        party.documentationFileId(), party.phone(), next, party.createdAt(), evaluationDate);
    PartyData saved = partyRepository.saveParty(updated);
    historyRepository.saveReviewHistory(new ReviewHistoryData(null, party.id(), null, party.state(), next,
        command.reason(), command.reviewerId(), evaluationDate));
    reviewCompletionPort.publish(new ReviewCompleted(party.createdByUserId(), "PARTY", party.id(),
        next, command.reason(), party.logoFileId()));
    return new ReviewPartyResult(saved);
  }
}

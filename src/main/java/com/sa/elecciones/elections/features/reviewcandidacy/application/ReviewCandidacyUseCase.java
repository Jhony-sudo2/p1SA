package com.sa.elecciones.elections.features.reviewcandidacy.application;

import com.sa.elecciones.elections.application.exception.ElectionConflictException;
import com.sa.elecciones.elections.application.exception.ElectionNotFoundException;
import com.sa.elecciones.elections.application.model.CandidacyData;
import com.sa.elecciones.elections.application.model.ReviewCompleted;
import com.sa.elecciones.elections.application.model.ReviewHistoryData;
import com.sa.elecciones.elections.application.port.out.ICandidacyRepository;
import com.sa.elecciones.elections.application.port.out.IElectionRepository;
import com.sa.elecciones.elections.application.port.out.IReviewCompletionPort;
import com.sa.elecciones.elections.application.port.out.IReviewHistoryRepository;
import com.sa.elecciones.elections.domain.ElectionState;
import com.sa.elecciones.elections.domain.PoliticalState;
import com.sa.elecciones.elections.domain.ReviewDecision;
import java.time.OffsetDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReviewCandidacyUseCase {
  private final ICandidacyRepository candidacyRepository;
  private final IElectionRepository electionRepository;
  private final IReviewHistoryRepository historyRepository;
  private final IReviewCompletionPort reviewCompletionPort;

  public ReviewCandidacyUseCase(ICandidacyRepository candidacyRepository,
      IElectionRepository electionRepository, IReviewHistoryRepository historyRepository,
      IReviewCompletionPort reviewCompletionPort) {
    this.candidacyRepository = candidacyRepository;
    this.electionRepository = electionRepository;
    this.historyRepository = historyRepository;
    this.reviewCompletionPort = reviewCompletionPort;
  }

  @Transactional
  public ReviewCandidacyResult execute(ReviewCandidacyCommand command) {
    if (command.evaluationDate() == null) {
      throw new IllegalArgumentException("Evaluation date is required");
    }
    CandidacyData candidacy = candidacyRepository.findCandidacyById(command.candidacyId())
        .orElseThrow(() -> new ElectionNotFoundException("Candidacy not found"));
    ElectionState electionState = electionRepository.findElectionById(candidacy.electionId())
        .orElseThrow(() -> new ElectionNotFoundException("Election not found")).state();
    if (electionState != ElectionState.CONFIGURACION
        || candidacy.state() != PoliticalState.PENDIENTE) {
      throw new ElectionConflictException("Only pending candidacies in CONFIGURACION can be reviewed");
    }
    if (command.decision() == null) {
      throw new IllegalArgumentException("Review decision is required");
    }
    if ((command.decision() == ReviewDecision.OBSERVAR || command.decision() == ReviewDecision.RECHAZAR)
        && (command.reason() == null || command.reason().isBlank())) {
      throw new IllegalArgumentException("A reason is required to observe or reject a candidacy");
    }
    PoliticalState next = switch (command.decision()) {
      case APROBAR -> PoliticalState.APROBADO;
      case OBSERVAR -> PoliticalState.OBSERVADO;
      case RECHAZAR -> PoliticalState.RECHAZADO;
    };
    OffsetDateTime evaluationDate = command.evaluationDate();
    CandidacyData updated = new CandidacyData(candidacy.id(), candidacy.electionId(),
        candidacy.electionCode(), candidacy.politicalPartyId(), candidacy.partyCode(),
        candidacy.createdByUserId(), candidacy.candidateCui(), candidacy.publicOffice(),
        candidacy.municipalityCode(), candidacy.photoFileId(), candidacy.legalDocumentFileId(),
        next, candidacy.createdAt(), evaluationDate);
    CandidacyData saved = candidacyRepository.saveCandidacy(updated);
    historyRepository.saveReviewHistory(new ReviewHistoryData(null, null, candidacy.id(), candidacy.state(), next,
        command.reason(), command.reviewerId(), evaluationDate));
    reviewCompletionPort.publish(new ReviewCompleted(candidacy.createdByUserId(), "CANDIDACY",
        candidacy.id(), next, command.reason(), candidacy.photoFileId()));
    return new ReviewCandidacyResult(saved);
  }
}

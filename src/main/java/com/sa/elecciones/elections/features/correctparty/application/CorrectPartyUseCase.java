package com.sa.elecciones.elections.features.correctparty.application;

import com.sa.elecciones.elections.application.ElectionFileRules;
import com.sa.elecciones.elections.application.exception.ElectionConflictException;
import com.sa.elecciones.elections.application.exception.ElectionForbiddenException;
import com.sa.elecciones.elections.application.exception.ElectionNotFoundException;
import com.sa.elecciones.elections.application.model.PartyData;
import com.sa.elecciones.elections.application.model.ReviewHistoryData;
import com.sa.elecciones.elections.application.model.ElectionData;
import com.sa.elecciones.elections.application.port.out.IFileStorage;
import com.sa.elecciones.elections.application.port.out.IElectionRepository;
import com.sa.elecciones.elections.application.port.out.IPartyRepository;
import com.sa.elecciones.elections.application.port.out.IReviewHistoryRepository;
import com.sa.elecciones.elections.domain.PoliticalState;
import com.sa.elecciones.elections.domain.ElectionState;
import com.sa.elecciones.elections.features.registerparty.application.RegisterPartyUseCase;
import java.time.OffsetDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CorrectPartyUseCase {
  private final IPartyRepository partyRepository;
  private final IReviewHistoryRepository historyRepository;
  private final IFileStorage fileStorage;
  private final IElectionRepository electionRepository;

  public CorrectPartyUseCase(IPartyRepository partyRepository,
      IReviewHistoryRepository historyRepository, IFileStorage fileStorage,
      IElectionRepository electionRepository) {
    this.partyRepository = partyRepository;
    this.historyRepository = historyRepository;
    this.fileStorage = fileStorage;
    this.electionRepository = electionRepository;
  }

  @Transactional
  public CorrectPartyResult execute(CorrectPartyCommand command) {
    if (command.evaluationDate() == null) {
      throw new IllegalArgumentException("Evaluation date is required");
    }
    PartyData current = partyRepository.findPartyById(command.partyId())
        .orElseThrow(() -> new ElectionNotFoundException("Party not found"));
    if (!current.createdByUserId().equals(command.representativeId())) {
      throw new ElectionForbiddenException("Only the party representative can correct this request");
    }
    if (current.state() != PoliticalState.OBSERVADO) {
      throw new ElectionConflictException("Only an OBSERVADO party request can be corrected");
    }
    ElectionData election = electionRepository.findElectionById(current.electionId())
        .orElseThrow(() -> new ElectionNotFoundException("Election not found"));
    if (election.state() != ElectionState.CONFIGURACION
        || !command.evaluationDate().isBefore(election.partyRegistrationDeadline())) {
      throw new ElectionConflictException("Party registration is closed");
    }
    RegisterPartyUseCase.validateFields(command.name(), command.acronym(), command.phone());
    ElectionFileRules.validateImage(command.logo(), "Logo");
    ElectionFileRules.validatePdf(command.documentation(), "Documentation");
    RegisterPartyUseCase.ensureUnique(current.electionCode(), command.name(), command.acronym(),
        command.representativeId(), current.id(), partyRepository);
    String logoId = null;
    String documentId = null;
    try {
      logoId = fileStorage.store("parties/logos", command.logo(), false);
      documentId = fileStorage.store("parties/documents", command.documentation(), false);
      OffsetDateTime evaluationDate = command.evaluationDate();
      PartyData updated = new PartyData(current.id(), current.electionId(), current.electionCode(),
          current.code(), current.createdByUserId(), command.name().trim(), command.acronym().trim(),
          logoId, documentId, command.phone().trim(), PoliticalState.PENDIENTE,
          current.createdAt(), evaluationDate);
      PartyData saved = partyRepository.saveParty(updated);
      historyRepository.saveReviewHistory(new ReviewHistoryData(null, current.id(), null, current.state(),
          PoliticalState.PENDIENTE, "Solicitud corregida por el representante", command.representativeId(), evaluationDate));
      deleteQuietly(current.logoFileId());
      deleteQuietly(current.documentationFileId());
      return new CorrectPartyResult(saved);
    } catch (RuntimeException exception) {
      deleteQuietly(logoId);
      deleteQuietly(documentId);
      throw exception;
    }
  }

  private void deleteQuietly(String fileId) {
    if (fileId != null) {
      try {
        fileStorage.delete(fileId);
      } catch (RuntimeException ignored) {
        // A failed compensating delete is handled by storage lifecycle cleanup.
      }
    }
  }
}

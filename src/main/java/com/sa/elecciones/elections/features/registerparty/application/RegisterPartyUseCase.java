package com.sa.elecciones.elections.features.registerparty.application;

import com.sa.elecciones.elections.application.ElectionFileRules;
import com.sa.elecciones.elections.application.exception.ElectionConflictException;
import com.sa.elecciones.elections.application.exception.ElectionNotFoundException;
import com.sa.elecciones.elections.application.model.ElectionData;
import com.sa.elecciones.elections.application.model.PartyData;
import com.sa.elecciones.elections.application.port.out.IElectionRepository;
import com.sa.elecciones.elections.application.port.out.IFileStorage;
import com.sa.elecciones.elections.application.port.out.IPartyRepository;
import com.sa.elecciones.elections.application.model.UploadedFile;
import com.sa.elecciones.elections.domain.ElectionState;
import com.sa.elecciones.elections.domain.PoliticalState;
import java.time.OffsetDateTime;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RegisterPartyUseCase {
  private final IElectionRepository electionRepository;
  private final IPartyRepository partyRepository;
  private final IFileStorage fileStorage;

  public RegisterPartyUseCase(IElectionRepository electionRepository, IPartyRepository partyRepository,
      IFileStorage fileStorage) {
    this.electionRepository = electionRepository;
    this.partyRepository = partyRepository;
    this.fileStorage = fileStorage;
  }

  @Transactional
  public RegisterPartyResult execute(RegisterPartyCommand command) {
    ElectionData election = electionRepository.findElectionByCode(command.electionCode())
        .orElseThrow(() -> new ElectionNotFoundException("Election not found"));
    requireOpenRegistration(election, election.partyRegistrationDeadline(), command.evaluationDate());
    validateFields(command.name(), command.acronym(), command.phone());
    ElectionFileRules.validateImage(command.logo(), "Logo");
    ElectionFileRules.validatePdf(command.documentation(), "Documentation");
    ensureUnique(election.code(), command.name(), command.acronym(), command.representativeId(), null);
    String logoId = null;
    String documentId = null;
    try {
      logoId = fileStorage.store("parties/logos", command.logo(), false);
      documentId = fileStorage.store("parties/documents", command.documentation(), false);
      OffsetDateTime evaluationDate = command.evaluationDate();
      PartyData party = new PartyData(null, election.id(), election.code(),
          "PAR-" + UUID.randomUUID().toString().toUpperCase(), command.representativeId(),
          command.name().trim(), command.acronym().trim(), logoId, documentId,
          command.phone().trim(), PoliticalState.PENDIENTE, evaluationDate, null);
      return new RegisterPartyResult(partyRepository.saveParty(party));
    } catch (RuntimeException exception) {
      deleteQuietly(logoId);
      deleteQuietly(documentId);
      throw exception;
    }
  }

  static void requireOpenRegistration(ElectionData election, OffsetDateTime deadline,
      OffsetDateTime evaluationDate) {
    if (evaluationDate == null) {
      throw new IllegalArgumentException("Evaluation date is required");
    }
    if (election.state() != ElectionState.CONFIGURACION || !evaluationDate.isBefore(deadline)) {
      throw new ElectionConflictException("Registration is closed for this election");
    }
  }

  public static void validateFields(String name, String acronym, String phone) {
    if (name == null || name.isBlank() || name.trim().length() > 100) {
      throw new IllegalArgumentException("Party name is required and must be at most 100 characters");
    }
    if (acronym == null || acronym.isBlank() || acronym.trim().length() > 10) {
      throw new IllegalArgumentException("Party acronym is required and must be at most 10 characters");
    }
    if (phone == null || !phone.trim().matches("\\d{8}")) {
      throw new IllegalArgumentException("Phone must contain exactly 8 digits");
    }
  }

  public static void ensureUnique(String electionCode, String name, String acronym, Long ownerId,
      Long excludingId, IPartyRepository repository) {
    if (repository.existsActiveName(electionCode, name, excludingId)) {
      throw new ElectionConflictException("Party name is already in use for this election");
    }
    if (repository.existsActiveAcronym(electionCode, acronym, excludingId)) {
      throw new ElectionConflictException("Party acronym is already in use for this election");
    }
    if (repository.existsActiveRepresentative(electionCode, ownerId, excludingId)) {
      throw new ElectionConflictException("Representative already has an active party in this election");
    }
  }

  private void ensureUnique(String electionCode, String name, String acronym, Long ownerId,
      Long excludingId) {
    ensureUnique(electionCode, name, acronym, ownerId, excludingId, partyRepository);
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

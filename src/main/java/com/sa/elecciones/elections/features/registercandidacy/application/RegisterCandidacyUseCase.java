package com.sa.elecciones.elections.features.registercandidacy.application;

import com.sa.elecciones.elections.application.ElectionFileRules;
import com.sa.elecciones.elections.application.exception.ElectionConflictException;
import com.sa.elecciones.elections.application.exception.ElectionNotFoundException;
import com.sa.elecciones.elections.application.model.CandidacyData;
import com.sa.elecciones.elections.application.model.ElectionData;
import com.sa.elecciones.elections.application.model.PartyData;
import com.sa.elecciones.elections.application.port.out.ICandidacyRepository;
import com.sa.elecciones.elections.application.port.out.IFileStorage;
import com.sa.elecciones.elections.application.port.out.IElectionRepository;
import com.sa.elecciones.elections.application.port.out.IPartyRepository;
import com.sa.elecciones.elections.application.port.out.IPollingStationRepository;
import com.sa.elecciones.elections.application.model.UploadedFile;
import com.sa.elecciones.elections.domain.ElectionState;
import com.sa.elecciones.elections.domain.PoliticalState;
import com.sa.elecciones.elections.domain.PublicOffice;
import com.sa.elecciones.integrations.renap.api.Citizen;
import com.sa.elecciones.integrations.renap.api.IRenap;
import com.sa.elecciones.territories.application.api.ITerritoryService;
import com.sa.elecciones.users.application.api.IUserLookUp;
import com.sa.elecciones.users.application.model.UserModel;
import java.time.OffsetDateTime;
import java.time.Period;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RegisterCandidacyUseCase {
  private final IElectionRepository electionRepository;
  private final IPartyRepository partyRepository;
  private final ICandidacyRepository candidacyRepository;
  private final ITerritoryService territoryService;
  private final IRenap renap;
  private final IFileStorage fileStorage;
  private final IPollingStationRepository stationRepository;
  private final IUserLookUp userLookUp;

  public RegisterCandidacyUseCase(IElectionRepository electionRepository,
      IPartyRepository partyRepository, ICandidacyRepository candidacyRepository,
      ITerritoryService territoryService, IRenap renap, IFileStorage fileStorage,
      IPollingStationRepository stationRepository, IUserLookUp userLookUp) {
    this.electionRepository = electionRepository;
    this.partyRepository = partyRepository;
    this.candidacyRepository = candidacyRepository;
    this.territoryService = territoryService;
    this.renap = renap;
    this.fileStorage = fileStorage;
    this.stationRepository = stationRepository;
    this.userLookUp = userLookUp;
  }

  @Transactional
  public RegisterCandidacyResult execute(RegisterCandidacyCommand command) {
    if (command.evaluationDate() == null) {
      throw new IllegalArgumentException("Evaluation date is required");
    }
    ElectionData election = electionRepository.findElectionByCode(command.electionCode())
        .orElseThrow(() -> new ElectionNotFoundException("Election not found"));
    if (election.state() != ElectionState.CONFIGURACION
        || !command.evaluationDate().isBefore(election.candidacyRegistrationDeadline())) {
      throw new ElectionConflictException("Candidacy registration is closed");
    }
    PartyData party = partyRepository.findPartyById(command.partyId())
        .orElseThrow(() -> new ElectionNotFoundException("Party not found"));
    if (!party.electionId().equals(election.id())
        || !party.createdByUserId().equals(command.representativeId())) {
      throw new ElectionConflictException("Party does not belong to this representative and election");
    }
    if (party.state() != PoliticalState.APROBADO) {
      throw new ElectionConflictException("Only an approved party can register candidacies");
    }
    String municipalityCode = validateOffice(command.publicOffice(), command.municipalityCode(), election);
    validateCitizen(command, election);
    if (candidacyRepository.existsActiveCandidate(election.id(), command.candidateCui(), null)) {
      throw new ElectionConflictException("Candidate already has an active candidacy in this election");
    }
    if (candidacyRepository.existsActiveOffice(election.id(), party.id(), command.publicOffice(),
        municipalityCode, null)) {
      throw new ElectionConflictException("Party already has an active candidacy for this office");
    }
    ElectionFileRules.validateImage(command.photo(), "Candidate photo");
    ElectionFileRules.validatePdf(command.legalDocument(), "Legal document");
    String photoId = null;
    String documentId = null;
    try {
      photoId = fileStorage.store("candidacies/photos", command.photo(), false);
      documentId = fileStorage.store("candidacies/documents", command.legalDocument(), false);
      OffsetDateTime evaluationDate = command.evaluationDate();
      CandidacyData saved = candidacyRepository.saveCandidacy(new CandidacyData(null, election.id(), election.code(), party.id(),
          party.code(), command.representativeId(), command.candidateCui().trim(), command.publicOffice(),
        municipalityCode, photoId, documentId, PoliticalState.PENDIENTE, evaluationDate, null));
      return new RegisterCandidacyResult(saved);
    } catch (RuntimeException exception) {
      deleteQuietly(photoId);
      deleteQuietly(documentId);
      throw exception;
    }
  }

  private String validateOffice(PublicOffice office, String municipalityCode, ElectionData election) {
    if (office == null) {
      throw new IllegalArgumentException("Public office is required");
    }
    if (office == PublicOffice.PRESIDENCIA && municipalityCode != null && !municipalityCode.isBlank()) {
      throw new IllegalArgumentException("Presidential candidacies cannot have a municipality");
    }
    if (office == PublicOffice.PRESIDENCIA) {
      return null;
    }
    if (office == PublicOffice.ALCALDIA) {
      if (municipalityCode == null || municipalityCode.isBlank()) {
        throw new IllegalArgumentException("Municipality is required for mayoral candidacies");
      }
      territoryService.getMunicipalityById(municipalityCode);
      if (!stationRepository.hasStationForMunicipality(election.id(), municipalityCode)) {
        throw new ElectionConflictException("Municipality has no polling station for this election");
      }
      return municipalityCode.trim();
    }
    throw new IllegalArgumentException("Unsupported public office");
  }

  private void validateCitizen(RegisterCandidacyCommand command, ElectionData election) {
    if (command.candidateCui() == null || !command.candidateCui().matches("\\d{13}")) {
      throw new IllegalArgumentException("Candidate CUI must contain 13 digits");
    }
    ensureCandidateIsNotRepresentative(command.representativeId(), command.candidateCui());
    Citizen citizen = renap.findCitizenByCui(command.candidateCui())
        .orElseThrow(() -> new ElectionConflictException("Candidate was not found in RENAP"));
    if (!citizen.enabled() || citizen.birthDate() == null) {
      throw new ElectionConflictException("Candidate is not enabled in RENAP");
    }
    int age = Period.between(citizen.birthDate(), election.startDate().toLocalDate()).getYears();
    if (age < 18) {
      throw new ElectionConflictException("Candidate must be at least 18 on election day");
    }
  }

  private void ensureCandidateIsNotRepresentative(Long representativeId, String candidateCui) {
    String representativeCui = userLookUp.findById(representativeId)
        .map(UserModel::cui)
        .orElseThrow(() -> new ElectionNotFoundException("Representative account not found"));
    if (representativeCui != null && representativeCui.trim().equals(candidateCui.trim())) {
      throw new ElectionConflictException("The party representative cannot be its own candidate");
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

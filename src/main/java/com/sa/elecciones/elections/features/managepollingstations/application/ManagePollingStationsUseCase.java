package com.sa.elecciones.elections.features.managepollingstations.application;

import com.sa.elecciones.elections.application.exception.ElectionConflictException;
import com.sa.elecciones.elections.application.exception.ElectionNotFoundException;
import com.sa.elecciones.elections.application.model.ElectionData;
import com.sa.elecciones.elections.application.model.PollingStationData;
import com.sa.elecciones.elections.application.port.out.IElectionRepository;
import com.sa.elecciones.elections.application.port.out.IPollingStationRepository;
import com.sa.elecciones.elections.domain.ElectionState;
import com.sa.elecciones.elections.domain.PublicOffice;
import com.sa.elecciones.elections.features.managepollingstations.application.port.out.IManagePollingStationsRepository;
import com.sa.elecciones.territories.application.api.ITerritoryService;
import java.time.OffsetDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ManagePollingStationsUseCase {
  private final IElectionRepository electionRepository;
  private final IPollingStationRepository stationRepository;
  private final IManagePollingStationsRepository manageRepository;
  private final ITerritoryService territoryService;

  public ManagePollingStationsUseCase(IElectionRepository electionRepository,
      IPollingStationRepository stationRepository, IManagePollingStationsRepository manageRepository,
      ITerritoryService territoryService) {
    this.electionRepository = electionRepository;
    this.stationRepository = stationRepository;
    this.manageRepository = manageRepository;
    this.territoryService = territoryService;
  }

  @Transactional(readOnly = true)
  public ManagePollingStationsResult list(String electionCode) {
    if (electionRepository.findElectionByCode(electionCode).isEmpty()) {
      throw new ElectionNotFoundException("Election not found");
    }
    return ManagePollingStationsResult.forList(manageRepository.findStationsByElectionCode(electionCode));
  }

  @Transactional
  public ManagePollingStationsResult create(PollingStationCommand command) {
    ElectionData election = requireConfigElection(command.electionCode());
    validate(command);
    ensureUnique(election.id(), command.code(), null);
    OffsetDateTime evaluationDate = command.evaluationDate();
    PollingStationData saved = manageRepository.saveStation(new PollingStationData(null, election.id(), election.code(),
        command.code().trim(), command.name().trim(), command.address().trim(),
        command.departmentCode().trim(), command.municipalityCode().trim(), evaluationDate, null));
    return ManagePollingStationsResult.forStation(saved);
  }

  @Transactional
  public ManagePollingStationsResult update(Long stationId, PollingStationCommand command) {
    PollingStationData current = stationRepository.findStationById(stationId)
        .orElseThrow(() -> new ElectionNotFoundException("Polling station not found"));
    ElectionData election = requireConfigElection(current.electionCode());
    if (command.electionCode() != null && !command.electionCode().equals(current.electionCode())) {
      throw new IllegalArgumentException("A polling station cannot be moved to another election");
    }
    validate(command);
    ensureUnique(election.id(), command.code(), stationId);
    if (!current.municipalityCode().equals(command.municipalityCode())
        && !manageRepository.hasOtherStationForMunicipality(election.id(), current.municipalityCode(), stationId)
        && manageRepository.hasActiveOffice(election.id(), PublicOffice.ALCALDIA,
            current.municipalityCode())) {
      throw new ElectionConflictException("Cannot remove the last station for a municipality with an approved mayoral candidacy");
    }
    PollingStationData saved = manageRepository.saveStation(new PollingStationData(current.id(), current.electionId(),
        current.electionCode(), command.code().trim(), command.name().trim(), command.address().trim(),
        command.departmentCode().trim(), command.municipalityCode().trim(), current.createdAt(),
        command.evaluationDate()));
    return ManagePollingStationsResult.forStation(saved);
  }

  @Transactional
  public void delete(Long stationId) {
    PollingStationData current = stationRepository.findStationById(stationId)
        .orElseThrow(() -> new ElectionNotFoundException("Polling station not found"));
    ElectionData election = requireConfigElection(current.electionCode());
    if (manageRepository.hasTables(stationId)) {
      throw new ElectionConflictException("Delete the station's tables before deleting the station");
    }
    if (!manageRepository.hasOtherStationForMunicipality(election.id(), current.municipalityCode(), stationId)
        && manageRepository.hasActiveOffice(election.id(), PublicOffice.ALCALDIA,
            current.municipalityCode())) {
      throw new ElectionConflictException("Cannot remove the last station for a municipality with an approved mayoral candidacy");
    }
    manageRepository.deleteStationById(stationId);
  }

  private ElectionData requireConfigElection(String code) {
    ElectionData election = electionRepository.findElectionByCode(code)
        .orElseThrow(() -> new ElectionNotFoundException("Election not found"));
    if (election.state() != ElectionState.CONFIGURACION) {
      throw new ElectionConflictException("Polling stations can only change during CONFIGURACION");
    }
    return election;
  }

  private void validate(PollingStationCommand command) {
    if (command.evaluationDate() == null || command.code() == null || command.code().isBlank() || command.code().trim().length() > 30
        || command.name() == null || command.name().isBlank() || command.name().trim().length() > 150
        || command.address() == null || command.address().isBlank() || command.address().trim().length() > 255
        || command.departmentCode() == null || command.departmentCode().isBlank()
        || command.municipalityCode() == null || command.municipalityCode().isBlank()) {
      throw new IllegalArgumentException("Polling station fields are invalid");
    }
    com.sa.elecciones.territories.application.api.Municipality municipality =
        territoryService.getMunicipalityById(command.municipalityCode());
    if (!municipality.departmentId().equals(command.departmentCode())) {
      throw new ElectionConflictException("Municipality does not belong to the selected department");
    }
    territoryService.getDepartmentById(command.departmentCode());
  }

  private void ensureUnique(Long electionId, String code, Long excludingId) {
    if (manageRepository.existsByElectionAndCode(electionId, code, excludingId)) {
      throw new ElectionConflictException("Polling station code already exists in this election");
    }
  }
}

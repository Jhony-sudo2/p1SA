package com.sa.elecciones.votaciones.feat.publishpreliminaryresults.application;

import com.sa.elecciones.elections.application.api.IElection;
import com.sa.elecciones.elections.application.model.ElectionData;
import com.sa.elecciones.elections.domain.ElectionState;
import com.sa.elecciones.votaciones.application.exception.VotacionesConflictException;
import com.sa.elecciones.votaciones.application.exception.VotacionesNotFoundException;
import com.sa.elecciones.votaciones.application.port.out.IElectionResultsRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PublishPreliminaryResultsUseCase {
  private final IElection electionService;
  private final IElectionResultsRepository resultsRepository;

  public PublishPreliminaryResultsUseCase(
      IElection electionService, IElectionResultsRepository resultsRepository) {
    this.electionService = electionService;
    this.resultsRepository = resultsRepository;
  }

  @Transactional
  public PublishPreliminaryResultsResult execute(PublishPreliminaryResultsCommand command) {
    if (command == null || command.electionId() == null || command.publicationDate() == null) {
      throw new IllegalArgumentException("Election id and publication date are required");
    }
    ElectionData election = electionService.findElectionByIdForUpdate(command.electionId())
        .orElseThrow(() -> new VotacionesNotFoundException("Election not found"));
    if (election.state() != ElectionState.CERRADA) {
      throw new VotacionesConflictException("Preliminary results require a closed election");
    }
    if (command.publicationDate().isBefore(election.endDate())) {
      throw new VotacionesConflictException("Preliminary results cannot be published before the election ends");
    }
    long unpublished = resultsRepository.countByElectionAndPublicationState(
        command.electionId(), "SIN_PUBLICAR");
    long allResults = unpublished
        + resultsRepository.countByElectionAndPublicationState(command.electionId(), "PRELIMINAR")
        + resultsRepository.countByElectionAndPublicationState(command.electionId(), "DEFINITIVO");
    if (unpublished == 0 || unpublished != allResults) {
      throw new VotacionesConflictException("All calculated results must be unpublished before preliminary publication");
    }
    int updated = resultsRepository.publishPreliminaryResults(
        command.electionId(), command.publicationDate());
    if (updated != unpublished) {
      throw new VotacionesConflictException("Results changed while preliminary publication was being processed");
    }
    return new PublishPreliminaryResultsResult(
        command.electionId(), updated, command.publicationDate());
  }
}

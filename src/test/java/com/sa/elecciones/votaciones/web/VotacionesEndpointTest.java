package com.sa.elecciones.votaciones.web;

import static com.sa.elecciones.votaciones.VotacionesTestFixtures.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.sa.elecciones.elections.domain.PublicOffice;
import com.sa.elecciones.shared.errors.InvalidUserException;
import com.sa.elecciones.votaciones.application.model.PublishedElectionResultsData;
import com.sa.elecciones.votaciones.feat.castvote.application.CastVoteCommand;
import com.sa.elecciones.votaciones.feat.castvote.application.CastVoteResult;
import com.sa.elecciones.votaciones.feat.consultballot.application.ConsultBallotQuery;
import com.sa.elecciones.votaciones.feat.consultballot.application.ConsultBallotResult;
import com.sa.elecciones.votaciones.feat.consultelectoralroll.application.ConsultElectoralRollQuery;
import com.sa.elecciones.votaciones.feat.consultelectoralroll.application.ConsultElectoralRollResult;
import com.sa.elecciones.votaciones.feat.consultfinalresults.application.ConsultFinalResultsQuery;
import com.sa.elecciones.votaciones.feat.consultfinalresults.application.ConsultFinalResultsResult;
import com.sa.elecciones.votaciones.feat.consultfinalresults.application.port.out.IFinalResultsPdfRenderer;
import com.sa.elecciones.votaciones.feat.consultparticipation.application.ConsultParticipationQuery;
import com.sa.elecciones.votaciones.feat.consultparticipation.application.ConsultParticipationResult;
import com.sa.elecciones.votaciones.feat.consultregistration.application.ConsultRegistrationQuery;
import com.sa.elecciones.votaciones.feat.consultregistration.application.ConsultRegistrationResult;
import com.sa.elecciones.votaciones.feat.publishpreliminaryresults.application.PublishPreliminaryResultsCommand;
import com.sa.elecciones.votaciones.feat.publishpreliminaryresults.application.PublishPreliminaryResultsResult;
import com.sa.elecciones.votaciones.feat.registerelectoral.application.RegisterElectoralCommand;
import com.sa.elecciones.votaciones.feat.registerelectoral.application.RegisterElectoralResult;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

class VotacionesEndpointTest {

  @Test
  void registerEndpointUsesAuthenticatedUserAndReturnsCreated() {
    com.sa.elecciones.votaciones.feat.registerelectoral.application.RegisterElectoralUseCase useCase =
        mock(com.sa.elecciones.votaciones.feat.registerelectoral.application.RegisterElectoralUseCase.class);
    LocalDate registrationDate = registrationDate();
    when(useCase.execute(any(RegisterElectoralCommand.class))).thenReturn(
        new RegisterElectoralResult(90L, "1234567890123", "Ana", "Pérez",
            LocalDate.of(1990, 2, 3), MUNICIPALITY_CODE, registrationDate,
            ELECTION_ID, TABLE_ID, STATION_ID));
    com.sa.elecciones.votaciones.feat.registerelectoral.web.RegisterElectoralEndPoint endpoint =
        new com.sa.elecciones.votaciones.feat.registerelectoral.web.RegisterElectoralEndPoint(useCase);

    assertThrows(InvalidUserException.class, () -> endpoint.registerElectoral(
        ELECTION_ID,
        new com.sa.elecciones.votaciones.feat.registerelectoral.web.RegisterElectoralRequest(registrationDate),
        null));
    org.springframework.http.ResponseEntity<com.sa.elecciones.votaciones.feat.registerelectoral.web.RegisterResponse> response =
        endpoint.registerElectoral(ELECTION_ID,
            new com.sa.elecciones.votaciones.feat.registerelectoral.web.RegisterElectoralRequest(registrationDate),
            USER_ID);

    assertEquals(201, response.getStatusCode().value());
    assertEquals(90L, response.getBody().id());
    assertEquals(STATION_ID, response.getBody().assignedPollingStationId());
    verify(useCase).execute(new RegisterElectoralCommand(ELECTION_ID, USER_ID, registrationDate));
  }

  @Test
  void castVoteEndpointRequiresUserAndReturnsCreated() {
    com.sa.elecciones.votaciones.feat.castvote.application.CastVoteUseCase useCase =
        mock(com.sa.elecciones.votaciones.feat.castvote.application.CastVoteUseCase.class);
    when(useCase.execute(any(CastVoteCommand.class)))
        .thenReturn(new CastVoteResult(ELECTION_ID, VOTE_DATE, true));
    com.sa.elecciones.votaciones.feat.castvote.web.CastVoteEndPoint endpoint =
        new com.sa.elecciones.votaciones.feat.castvote.web.CastVoteEndPoint(useCase);
    com.sa.elecciones.votaciones.feat.castvote.web.CastVoteRequest request =
        new com.sa.elecciones.votaciones.feat.castvote.web.CastVoteRequest(VOTE_DATE, List.of(
            new com.sa.elecciones.votaciones.feat.castvote.web.CastVoteRequest.SelectionRequest(
                "PRESIDENCIA", 55L, false)));

    assertThrows(InvalidUserException.class, () -> endpoint.handle(ELECTION_ID, request, null));
    org.springframework.http.ResponseEntity<com.sa.elecciones.votaciones.feat.castvote.web.CastVoteResponse> response =
        endpoint.handle(ELECTION_ID, request, USER_ID);

    assertEquals(201, response.getStatusCode().value());
    assertTrue(response.getBody().accepted());
    verify(useCase).execute(new CastVoteCommand(ELECTION_ID, USER_ID, VOTE_DATE,
        List.of(new com.sa.elecciones.votaciones.feat.castvote.application.VoteSelectionCommand(
            "PRESIDENCIA", 55L, false))));
  }

  @Test
  void personalConsultationEndpointsRequireUserId() {
    com.sa.elecciones.votaciones.feat.consultballot.application.ConsultBallotUseCase ballotUseCase =
        mock(com.sa.elecciones.votaciones.feat.consultballot.application.ConsultBallotUseCase.class);
    com.sa.elecciones.votaciones.feat.consultregistration.application.ConsultRegistrationUseCase registrationUseCase =
        mock(com.sa.elecciones.votaciones.feat.consultregistration.application.ConsultRegistrationUseCase.class);

    com.sa.elecciones.votaciones.feat.consultballot.web.ConsultBallotEndPoint ballotEndpoint =
        new com.sa.elecciones.votaciones.feat.consultballot.web.ConsultBallotEndPoint(ballotUseCase);
    com.sa.elecciones.votaciones.feat.consultregistration.web.ConsultRegistrationEndPoint registrationEndpoint =
        new com.sa.elecciones.votaciones.feat.consultregistration.web.ConsultRegistrationEndPoint(registrationUseCase);

    assertThrows(InvalidUserException.class, () -> ballotEndpoint.handle(ELECTION_ID, null));
    assertThrows(InvalidUserException.class, () -> registrationEndpoint.handle(ELECTION_ID, null));
  }

  @Test
  void publicQueryEndpointsPassTheirFiltersToUseCases() {
    com.sa.elecciones.votaciones.feat.consultelectoralroll.application.ConsultElectoralRollUseCase rollUseCase =
        mock(com.sa.elecciones.votaciones.feat.consultelectoralroll.application.ConsultElectoralRollUseCase.class);
    com.sa.elecciones.votaciones.feat.consultparticipation.application.ConsultParticipationUseCase participationUseCase =
        mock(com.sa.elecciones.votaciones.feat.consultparticipation.application.ConsultParticipationUseCase.class);
    com.sa.elecciones.votaciones.feat.consultpreliminaryresults.application.ConsultPreliminaryResultsUseCase preliminaryUseCase =
        mock(com.sa.elecciones.votaciones.feat.consultpreliminaryresults.application.ConsultPreliminaryResultsUseCase.class);
    when(rollUseCase.execute(any(ConsultElectoralRollQuery.class))).thenReturn(
        new ConsultElectoralRollResult(ELECTION_ID, List.of(), List.of(), 2, 10, 0));
    when(participationUseCase.execute(any(ConsultParticipationQuery.class))).thenReturn(
        new ConsultParticipationResult(ELECTION_ID, List.of()));
    PublishedElectionResultsData results = publishedResults("PRELIMINAR");
    when(preliminaryUseCase.execute(any(
        com.sa.elecciones.votaciones.feat.consultpreliminaryresults.application.ConsultPreliminaryResultsQuery.class)))
        .thenReturn(new com.sa.elecciones.votaciones.feat.consultpreliminaryresults.application.ConsultPreliminaryResultsResult(results));

    com.sa.elecciones.votaciones.feat.consultelectoralroll.web.ConsultElectoralRollEndPoint rollEndpoint =
        new com.sa.elecciones.votaciones.feat.consultelectoralroll.web.ConsultElectoralRollEndPoint(rollUseCase);
    com.sa.elecciones.votaciones.feat.consultparticipation.web.ConsultParticipationEndPoint participationEndpoint =
        new com.sa.elecciones.votaciones.feat.consultparticipation.web.ConsultParticipationEndPoint(participationUseCase);
    com.sa.elecciones.votaciones.feat.consultpreliminaryresults.web.ConsultPreliminaryResultsEndPoint preliminaryEndpoint =
        new com.sa.elecciones.votaciones.feat.consultpreliminaryresults.web.ConsultPreliminaryResultsEndPoint(preliminaryUseCase);

    assertEquals(2, rollEndpoint.handle(ELECTION_ID, DEPARTMENT_CODE, MUNICIPALITY_CODE,
        STATION_ID, TABLE_ID, 2, 10).page());
    assertEquals(ELECTION_ID, participationEndpoint.handle(ELECTION_ID, DEPARTMENT_CODE, null).electionId());
    assertEquals("PRELIMINAR", preliminaryEndpoint.handle(ELECTION_ID, "NACIONAL", "NACIONAL")
        .publicationState());
    verify(rollUseCase).execute(new ConsultElectoralRollQuery(
        ELECTION_ID, DEPARTMENT_CODE, MUNICIPALITY_CODE, STATION_ID, TABLE_ID, 2, 10));
    verify(participationUseCase).execute(new ConsultParticipationQuery(
        ELECTION_ID, DEPARTMENT_CODE, null));
  }

  @Test
  void preliminaryPublicationEndpointForwardsPublicationDate() {
    com.sa.elecciones.votaciones.feat.publishpreliminaryresults.application.PublishPreliminaryResultsUseCase useCase =
        mock(com.sa.elecciones.votaciones.feat.publishpreliminaryresults.application.PublishPreliminaryResultsUseCase.class);
    when(useCase.execute(any(PublishPreliminaryResultsCommand.class)))
        .thenReturn(new PublishPreliminaryResultsResult(ELECTION_ID, 2, VOTE_DATE));
    com.sa.elecciones.votaciones.feat.publishpreliminaryresults.web.PublishPreliminaryResultsEndPoint endpoint =
        new com.sa.elecciones.votaciones.feat.publishpreliminaryresults.web.PublishPreliminaryResultsEndPoint(useCase);

    com.sa.elecciones.votaciones.feat.publishpreliminaryresults.web.PublishPreliminaryResultsResponse response =
        endpoint.handle(ELECTION_ID,
            new com.sa.elecciones.votaciones.feat.publishpreliminaryresults.web.PublishPreliminaryResultsRequest(VOTE_DATE));

    assertEquals("PRELIMINAR", response.publicationState());
    verify(useCase).execute(new PublishPreliminaryResultsCommand(ELECTION_ID, VOTE_DATE));
  }

  @Test
  void finalResultsEndpointReturnsJsonOrPdfAndRejectsUnknownFormat() {
    com.sa.elecciones.votaciones.feat.consultfinalresults.application.ConsultFinalResultsUseCase useCase =
        mock(com.sa.elecciones.votaciones.feat.consultfinalresults.application.ConsultFinalResultsUseCase.class);
    IFinalResultsPdfRenderer pdfRenderer = mock(IFinalResultsPdfRenderer.class);
    PublishedElectionResultsData results = publishedResults("FINAL");
    when(useCase.execute(any(ConsultFinalResultsQuery.class)))
        .thenReturn(new ConsultFinalResultsResult(results));
    when(pdfRenderer.render(results)).thenReturn(new byte[] {1, 2, 3});
    com.sa.elecciones.votaciones.feat.consultfinalresults.web.ConsultFinalResultsEndPoint endpoint =
        new com.sa.elecciones.votaciones.feat.consultfinalresults.web.ConsultFinalResultsEndPoint(
            useCase, pdfRenderer);

    org.springframework.http.ResponseEntity<?> json =
        endpoint.handle(ELECTION_ID, "NACIONAL", "NACIONAL", " json ", null);
    org.springframework.http.ResponseEntity<?> pdf =
        endpoint.handle(ELECTION_ID, "NACIONAL", "NACIONAL", "pdf", null);

    assertEquals(MediaType.APPLICATION_JSON, json.getHeaders().getContentType());
    assertEquals(MediaType.APPLICATION_PDF, pdf.getHeaders().getContentType());
    assertEquals("attachment; filename=final-results-1.pdf",
        pdf.getHeaders().getFirst(HttpHeaders.CONTENT_DISPOSITION));
    assertThrows(IllegalArgumentException.class,
        () -> endpoint.handle(ELECTION_ID, "NACIONAL", "NACIONAL", "csv", null));
    verify(pdfRenderer).render(results);

    org.springframework.http.ResponseEntity<?> pdfByAccept =
        endpoint.handle(ELECTION_ID, "NACIONAL", "NACIONAL", null, "application/pdf");
    org.springframework.http.ResponseEntity<?> jsonByAccept =
        endpoint.handle(ELECTION_ID, "NACIONAL", "NACIONAL", null, "application/json");
    org.springframework.http.ResponseEntity<?> jsonByDefault =
        endpoint.handle(ELECTION_ID, "NACIONAL", "NACIONAL", null, "*/*");

    assertEquals(MediaType.APPLICATION_PDF, pdfByAccept.getHeaders().getContentType());
    assertEquals(MediaType.APPLICATION_JSON, jsonByAccept.getHeaders().getContentType());
    assertEquals(MediaType.APPLICATION_JSON, jsonByDefault.getHeaders().getContentType());
    assertThrows(IllegalArgumentException.class,
        () -> endpoint.handle(ELECTION_ID, "NACIONAL", "NACIONAL", null, "text/csv"));
  }

  private PublishedElectionResultsData publishedResults(String state) {
    return new PublishedElectionResultsData(
        ELECTION_ID, "ELEC-2027", "Elecciones 2027", "NACIONAL", "NACIONAL", state,
        List.of(result(PublicOffice.PRESIDENCIA, "NACIONAL", "NACIONAL", state)));
  }
}

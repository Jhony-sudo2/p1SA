package com.sa.elecciones.votaciones.web;

import static com.sa.elecciones.votaciones.VotacionesTestFixtures.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.sa.elecciones.elections.domain.PublicOffice;
import com.sa.elecciones.votaciones.application.model.PublishedElectionResultsData;
import com.sa.elecciones.votaciones.feat.castvote.application.CastVoteResult;
import com.sa.elecciones.votaciones.feat.castvote.application.VoteSelectionCommand;
import com.sa.elecciones.votaciones.feat.consultelectoralroll.application.ConsultElectoralRollResult;
import com.sa.elecciones.votaciones.feat.consultelectoralroll.application.ElectoralRollEntryData;
import com.sa.elecciones.votaciones.feat.consultelectoralroll.application.ElectoralTableOccupancyData;
import com.sa.elecciones.votaciones.feat.consultparticipation.application.ConsultParticipationResult;
import com.sa.elecciones.votaciones.feat.consultparticipation.application.ParticipationMetricData;
import com.sa.elecciones.votaciones.feat.consultregistration.application.ConsultRegistrationResult;
import com.sa.elecciones.votaciones.feat.publishpreliminaryresults.application.PublishPreliminaryResultsResult;
import com.sa.elecciones.votaciones.feat.registerelectoral.application.RegisterElectoralResult;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class VotacionesWebMapperTest {

  @Test
  void mapsCastVoteRequestAndResult() {
    com.sa.elecciones.votaciones.feat.castvote.web.CastVoteRequest request =
        new com.sa.elecciones.votaciones.feat.castvote.web.CastVoteRequest(
            VOTE_DATE,
            List.of(new com.sa.elecciones.votaciones.feat.castvote.web.CastVoteRequest.SelectionRequest(
                "PRESIDENCIA", 55L, false)));

    com.sa.elecciones.votaciones.feat.castvote.application.CastVoteCommand command =
        com.sa.elecciones.votaciones.feat.castvote.web.Mapper.toCommand(ELECTION_ID, USER_ID, request);
    com.sa.elecciones.votaciones.feat.castvote.web.CastVoteResponse response =
        com.sa.elecciones.votaciones.feat.castvote.web.Mapper.toResponse(
            new CastVoteResult(ELECTION_ID, VOTE_DATE, true));

    assertEquals(ELECTION_ID, command.electionId());
    assertEquals(USER_ID, command.userId());
    assertEquals(VOTE_DATE, command.evaluationDate());
    assertEquals(new VoteSelectionCommand("PRESIDENCIA", 55L, false), command.selections().get(0));
    assertEquals(ELECTION_ID, response.electionId());
    assertEquals(VOTE_DATE, response.acceptedAt());
    assertEquals(true, response.accepted());
  }

  @Test
  void mapsConsultBallotRequestAndCandidateOptions() {
    com.sa.elecciones.votaciones.feat.consultballot.web.ConsultBallotRequest request =
        new com.sa.elecciones.votaciones.feat.consultballot.web.ConsultBallotRequest(ELECTION_ID, USER_ID);
    com.sa.elecciones.votaciones.feat.consultballot.application.ConsultBallotQuery query =
        com.sa.elecciones.votaciones.feat.consultballot.web.Mapper.toQuery(request);
    com.sa.elecciones.votaciones.feat.consultballot.web.ConsultBallotResponse response =
        com.sa.elecciones.votaciones.feat.consultballot.web.Mapper.toResponse(
            new com.sa.elecciones.votaciones.feat.consultballot.application.ConsultBallotResult(
                ELECTION_ID, MUNICIPALITY_CODE,
                List.of(candidacy(55L, PublicOffice.PRESIDENCIA, null)),
                List.of(candidacy(56L, PublicOffice.ALCALDIA, MUNICIPALITY_CODE))));

    assertEquals(USER_ID, query.userId());
    assertEquals(ELECTION_ID, query.electionId());
    assertEquals("PRESIDENCIA", response.presidentialCandidates().get(0).publicOffice());
    assertEquals("PAR-001", response.presidentialCandidates().get(0).partyCode());
    assertEquals(MUNICIPALITY_CODE, response.mayoralCandidates().get(0).municipalityCode());
  }

  @Test
  void mapsElectoralRollFiltersRegistrationsAndOccupancy() {
    com.sa.elecciones.votaciones.feat.consultelectoralroll.web.ConsultElectoralRollRequest request =
        new com.sa.elecciones.votaciones.feat.consultelectoralroll.web.ConsultElectoralRollRequest(
            ELECTION_ID, DEPARTMENT_CODE, MUNICIPALITY_CODE, STATION_ID, TABLE_ID, 1, 25);
    com.sa.elecciones.votaciones.feat.consultelectoralroll.application.ConsultElectoralRollResult result =
        new ConsultElectoralRollResult(
            ELECTION_ID,
            List.of(new ElectoralRollEntryData(
                90L, USER_ID, DEPARTMENT_CODE, MUNICIPALITY_CODE, STATION_ID, "CENTRO-01",
                "Centro", "Avenida", TABLE_ID, "MESA-40", REGISTERED_AT)),
            List.of(new ElectoralTableOccupancyData(
                TABLE_ID, STATION_ID, "CENTRO-01", "Centro", DEPARTMENT_CODE,
                MUNICIPALITY_CODE, "MESA-40", 10, 5, 5, new BigDecimal("50.00"))),
            1, 25, 1);

    com.sa.elecciones.votaciones.feat.consultelectoralroll.application.ConsultElectoralRollQuery query =
        com.sa.elecciones.votaciones.feat.consultelectoralroll.web.Mapper.toQuery(request);
    com.sa.elecciones.votaciones.feat.consultelectoralroll.web.ConsultElectoralRollResponse response =
        com.sa.elecciones.votaciones.feat.consultelectoralroll.web.Mapper.toResponse(result);

    assertEquals(1, query.page());
    assertEquals(25, query.size());
    assertEquals(USER_ID, response.registrations().get(0).userId());
    assertEquals(5, response.tables().get(0).available());
    assertEquals(new BigDecimal("50.00"), response.tables().get(0).occupancyPercentage());
    assertEquals(1, response.totalRegistrations());
  }

  @Test
  void mapsParticipationQueryAndMetrics() {
    com.sa.elecciones.votaciones.feat.consultparticipation.web.ConsultParticipationRequest request =
        new com.sa.elecciones.votaciones.feat.consultparticipation.web.ConsultParticipationRequest(
            ELECTION_ID, DEPARTMENT_CODE, null);
    com.sa.elecciones.votaciones.feat.consultparticipation.application.ConsultParticipationResult result =
        new ConsultParticipationResult(ELECTION_ID, List.of(new ParticipationMetricData(
            "DEPARTAMENTAL", DEPARTMENT_CODE, 100, 40,
            new BigDecimal("40.00"), new BigDecimal("60.00"))));

    com.sa.elecciones.votaciones.feat.consultparticipation.application.ConsultParticipationQuery query =
        com.sa.elecciones.votaciones.feat.consultparticipation.web.Mapper.toQuery(request);
    com.sa.elecciones.votaciones.feat.consultparticipation.web.ConsultParticipationResponse response =
        com.sa.elecciones.votaciones.feat.consultparticipation.web.Mapper.toResponse(result);

    assertEquals(DEPARTMENT_CODE, query.departmentCode());
    assertEquals("DEPARTAMENTAL", response.metrics().get(0).scope());
    assertEquals(40, response.metrics().get(0).participants());
    assertEquals(new BigDecimal("60.00"), response.metrics().get(0).abstentionPercentage());
  }

  @Test
  void mapsRegistrationDetails() {
    com.sa.elecciones.votaciones.feat.consultregistration.web.ConsultRegistrationRequest request =
        new com.sa.elecciones.votaciones.feat.consultregistration.web.ConsultRegistrationRequest(
            ELECTION_ID, USER_ID);
    com.sa.elecciones.votaciones.feat.consultregistration.application.ConsultRegistrationQuery query =
        com.sa.elecciones.votaciones.feat.consultregistration.web.Mapper.toQuery(request);
    com.sa.elecciones.votaciones.feat.consultregistration.web.ConsultRegistrationResponse response =
        com.sa.elecciones.votaciones.feat.consultregistration.web.Mapper.toResponse(
            new ConsultRegistrationResult(registration(), election(
                com.sa.elecciones.elections.domain.ElectionState.ABIERTA), station(), table()));

    assertEquals(USER_ID, query.userId());
    assertEquals(ELECTION_ID, response.electionId());
    assertEquals(MUNICIPALITY_CODE, response.municipalityCode());
    assertEquals("MESA-40", response.electoralTableCode());
    assertEquals(REGISTERED_AT, response.registeredAt());
  }

  @Test
  void mapsPreliminaryAndFinalResultSummaries() {
    PublishedElectionResultsData results = new PublishedElectionResultsData(
        ELECTION_ID, "ELEC-2027", "Elecciones 2027", "NACIONAL", "NACIONAL", "PRELIMINAR",
        List.of(result(PublicOffice.PRESIDENCIA, "NACIONAL", "NACIONAL", "PRELIMINAR")));
    com.sa.elecciones.votaciones.feat.consultpreliminaryresults.application.ConsultPreliminaryResultsResult preliminary =
        new com.sa.elecciones.votaciones.feat.consultpreliminaryresults.application.ConsultPreliminaryResultsResult(results);
    com.sa.elecciones.votaciones.feat.consultfinalresults.application.ConsultFinalResultsResult finalResults =
        new com.sa.elecciones.votaciones.feat.consultfinalresults.application.ConsultFinalResultsResult(results);

    com.sa.elecciones.votaciones.feat.consultpreliminaryresults.web.ConsultPreliminaryResultsResponse preliminaryResponse =
        com.sa.elecciones.votaciones.feat.consultpreliminaryresults.web.Mapper.toResponse(preliminary);
    com.sa.elecciones.votaciones.feat.consultfinalresults.web.ConsultFinalResultsResponse finalResponse =
        com.sa.elecciones.votaciones.feat.consultfinalresults.web.Mapper.toResponse(finalResults);

    assertEquals("ELEC-2027", preliminaryResponse.electionCode());
    assertEquals(201L, preliminaryResponse.offices().get(0).candidates().get(0).candidacyId());
    assertEquals("PRESIDENCIA", finalResponse.offices().get(0).publicOffice());
    assertEquals(4L, finalResponse.offices().get(0).totalVotes());
    assertEquals(new BigDecimal("75.00"), finalResponse.offices().get(0).candidates().get(0).percentage());
  }

  @Test
  void mapsRegistrationCreationAndPreliminaryPublication() {
    LocalDate date = registrationDate();
    RegisterElectoralResult registrationResult = new RegisterElectoralResult(
        90L, "1234567890123", "Ana", "Pérez", LocalDate.of(1990, 2, 3),
        MUNICIPALITY_CODE, date, ELECTION_ID, TABLE_ID, STATION_ID);
    com.sa.elecciones.votaciones.feat.registerelectoral.web.RegisterElectoralRequest registrationRequest =
        new com.sa.elecciones.votaciones.feat.registerelectoral.web.RegisterElectoralRequest(date);

    com.sa.elecciones.votaciones.feat.registerelectoral.application.RegisterElectoralCommand registrationCommand =
        com.sa.elecciones.votaciones.feat.registerelectoral.web.Mapper.toCommand(
            registrationRequest, ELECTION_ID, USER_ID);
    com.sa.elecciones.votaciones.feat.registerelectoral.web.RegisterResponse registrationResponse =
        com.sa.elecciones.votaciones.feat.registerelectoral.web.Mapper.toResponse(registrationResult);
    com.sa.elecciones.votaciones.feat.publishpreliminaryresults.web.PublishPreliminaryResultsRequest publicationRequest =
        new com.sa.elecciones.votaciones.feat.publishpreliminaryresults.web.PublishPreliminaryResultsRequest(VOTE_DATE);
    com.sa.elecciones.votaciones.feat.publishpreliminaryresults.application.PublishPreliminaryResultsCommand publicationCommand =
        com.sa.elecciones.votaciones.feat.publishpreliminaryresults.web.Mapper.toCommand(
            ELECTION_ID, publicationRequest);
    com.sa.elecciones.votaciones.feat.publishpreliminaryresults.web.PublishPreliminaryResultsResponse publicationResponse =
        com.sa.elecciones.votaciones.feat.publishpreliminaryresults.web.Mapper.toResponse(
            new PublishPreliminaryResultsResult(ELECTION_ID, 2, VOTE_DATE));

    assertEquals(ELECTION_ID, registrationCommand.electionId());
    assertEquals(USER_ID, registrationCommand.userId());
    assertEquals(date, registrationResponse.registeredAt());
    assertEquals(STATION_ID, registrationResponse.assignedPollingStationId());
    assertEquals(VOTE_DATE, publicationCommand.publicationDate());
    assertEquals("PRELIMINAR", publicationResponse.publicationState());
    assertEquals(2, publicationResponse.publishedResultRows());
  }
}

package com.sa.elecciones.votaciones;

import com.sa.elecciones.elections.application.model.CandidacyData;
import com.sa.elecciones.elections.application.model.ElectionData;
import com.sa.elecciones.elections.application.model.ElectoralTableData;
import com.sa.elecciones.elections.application.model.PollingStationData;
import com.sa.elecciones.elections.domain.ElectionState;
import com.sa.elecciones.elections.domain.PoliticalState;
import com.sa.elecciones.elections.domain.PublicOffice;
import com.sa.elecciones.votaciones.application.model.ElectionResultData;
import com.sa.elecciones.votaciones.application.model.ElectionResultDetailData;
import com.sa.elecciones.votaciones.application.model.RegisterElectoralData;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

public final class VotacionesTestFixtures {
  public static final Long ELECTION_ID = 1L;
  public static final Long USER_ID = 7L;
  public static final Long TABLE_ID = 40L;
  public static final Long STATION_ID = 30L;
  public static final String DEPARTMENT_CODE = "01";
  public static final String MUNICIPALITY_CODE = "0101";
  public static final OffsetDateTime ELECTION_START =
      OffsetDateTime.parse("2027-06-01T06:00:00-06:00");
  public static final OffsetDateTime ELECTION_END =
      OffsetDateTime.parse("2027-06-01T18:00:00-06:00");
  public static final OffsetDateTime VOTE_DATE =
      OffsetDateTime.parse("2027-06-01T12:00:00-06:00");
  public static final OffsetDateTime REGISTERED_AT =
      OffsetDateTime.parse("2027-05-20T00:00:00-06:00");

  private VotacionesTestFixtures() {}

  public static ElectionData election(ElectionState state) {
    return new ElectionData(
        ELECTION_ID,
        "ELEC-2027",
        "Elecciones generales 2027",
        OffsetDateTime.parse("2027-01-15T23:59:00-06:00"),
        OffsetDateTime.parse("2027-02-15T23:59:00-06:00"),
        OffsetDateTime.parse("2027-05-15T23:59:00-06:00"),
        ELECTION_START,
        ELECTION_END,
        OffsetDateTime.parse("2026-11-01T09:00:00-06:00"),
        null,
        state);
  }

  public static RegisterElectoralData registration() {
    return registration(ELECTION_ID, USER_ID, TABLE_ID, DEPARTMENT_CODE, MUNICIPALITY_CODE);
  }

  public static RegisterElectoralData registration(
      Long electionId, Long userId, Long tableId, String departmentCode, String municipalityCode) {
    return new RegisterElectoralData(
        90L, electionId, userId, tableId, departmentCode, municipalityCode, true, REGISTERED_AT);
  }

  public static CandidacyData candidacy(Long id, PublicOffice office, String municipalityCode) {
    return new CandidacyData(
        id, ELECTION_ID, "ELEC-2027", 10L, "PAR-001", 20L, "1234567890123", office,
        municipalityCode, "photo-" + id, "legal-" + id, PoliticalState.APROBADO,
        OffsetDateTime.parse("2027-02-20T10:00:00-06:00"), null);
  }

  public static PollingStationData station() {
    return station(STATION_ID, DEPARTMENT_CODE, MUNICIPALITY_CODE, "CENTRO-01");
  }

  public static PollingStationData station(
      Long id, String departmentCode, String municipalityCode, String code) {
    return new PollingStationData(
        id, ELECTION_ID, "ELEC-2027", code, "Centro " + code, "Avenida Central",
        departmentCode, municipalityCode, REGISTERED_AT, null);
  }

  public static ElectoralTableData table() {
    return table(TABLE_ID, STATION_ID, 5);
  }

  public static ElectoralTableData table(Long id, Long stationId, Integer remainingCapacity) {
    return new ElectoralTableData(
        id, stationId, "CENTRO-01", "MESA-" + id, remainingCapacity, REGISTERED_AT, null);
  }

  public static ElectionResultData result(
      PublicOffice office, String scope, String scopeCode, String publicationState) {
    return new ElectionResultData(
        101L, ELECTION_ID, office, scope, scopeCode, 1L, new BigDecimal("25.00"), 4L,
        publicationState, VOTE_DATE, null,
        List.of(new ElectionResultDetailData(201L, 3L, new BigDecimal("75.00"))));
  }

  public static LocalDate registrationDate() {
    return LocalDate.of(2027, 5, 20);
  }
}

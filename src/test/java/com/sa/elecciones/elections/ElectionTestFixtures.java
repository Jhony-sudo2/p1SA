package com.sa.elecciones.elections;

import com.sa.elecciones.elections.application.model.CandidacyData;
import com.sa.elecciones.elections.application.model.ElectoralTableData;
import com.sa.elecciones.elections.application.model.ElectionData;
import com.sa.elecciones.elections.application.model.PartyData;
import com.sa.elecciones.elections.application.model.PollingStationData;
import com.sa.elecciones.elections.application.model.UploadedFile;
import com.sa.elecciones.elections.domain.ElectionState;
import com.sa.elecciones.elections.domain.PoliticalState;
import com.sa.elecciones.elections.domain.PublicOffice;
import java.time.OffsetDateTime;

final class ElectionTestFixtures {
  static final String ELECTION_CODE = "ELEC-2027";
  static final OffsetDateTime EVALUATION_DATE = OffsetDateTime.parse("2026-12-01T12:00:00-06:00");
  static final OffsetDateTime PARTY_DEADLINE = OffsetDateTime.parse("2027-01-15T23:59:00-06:00");
  static final OffsetDateTime CANDIDACY_DEADLINE = OffsetDateTime.parse("2027-02-15T23:59:00-06:00");
  static final OffsetDateTime VOTER_DEADLINE = OffsetDateTime.parse("2027-03-15T23:59:00-06:00");
  static final OffsetDateTime ELECTION_START = OffsetDateTime.parse("2027-06-01T06:00:00-06:00");
  static final OffsetDateTime ELECTION_END = OffsetDateTime.parse("2027-06-01T18:00:00-06:00");

  private ElectionTestFixtures() {}

  static ElectionData election(ElectionState state) {
    return new ElectionData(1L, ELECTION_CODE, "Elecciones generales 2027", PARTY_DEADLINE,
        CANDIDACY_DEADLINE, VOTER_DEADLINE, ELECTION_START, ELECTION_END,
        OffsetDateTime.parse("2026-11-01T09:00:00-06:00"), null, state);
  }

  static PartyData party(PoliticalState state) {
    return new PartyData(10L, 1L, ELECTION_CODE, "PAR-001", 7L, "Partido Uno", "P1",
        "logo-1", "document-1", "55551234", state,
        OffsetDateTime.parse("2026-12-02T10:00:00-06:00"), null);
  }

  static CandidacyData candidacy(PoliticalState state) {
    return new CandidacyData(20L, 1L, ELECTION_CODE, 10L, "PAR-001", 7L,
        "1234567890123", PublicOffice.PRESIDENCIA, null, "photo-1", "legal-1", state,
        OffsetDateTime.parse("2027-01-20T10:00:00-06:00"), null);
  }

  static PollingStationData station() {
    return new PollingStationData(30L, 1L, ELECTION_CODE, "CENTRO-01", "Centro Central",
        "Avenida Central", "01", "0101",
        OffsetDateTime.parse("2027-01-01T10:00:00-06:00"), null);
  }

  static ElectoralTableData table() {
    return new ElectoralTableData(40L, 30L, "CENTRO-01", "MESA-01", 400,
        OffsetDateTime.parse("2027-01-01T10:00:00-06:00"), null);
  }

  static UploadedFile png() {
    return new UploadedFile("image.png", "image/png",
        new byte[] {(byte) 0x89, 0x50, 0x4e, 0x47, 0x0d, 0x0a, 0x1a, 0x0a});
  }

  static UploadedFile pdf() {
    return new UploadedFile("document.pdf", "application/pdf", "%PDF-1.7".getBytes());
  }
}

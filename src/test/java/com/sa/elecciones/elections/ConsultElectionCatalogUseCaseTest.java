package com.sa.elecciones.elections;

import static com.sa.elecciones.elections.ElectionTestFixtures.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import com.sa.elecciones.elections.application.exception.ElectionNotFoundException;
import com.sa.elecciones.elections.application.model.CandidacyData;
import com.sa.elecciones.elections.application.model.PartyData;
import com.sa.elecciones.elections.application.port.out.ICandidacyRepository;
import com.sa.elecciones.elections.application.port.out.IElectionRepository;
import com.sa.elecciones.elections.application.port.out.IPartyRepository;
import com.sa.elecciones.elections.domain.PoliticalState;
import com.sa.elecciones.elections.features.consultcatalog.application.ConsultElectionCatalogQuery;
import com.sa.elecciones.elections.features.consultcatalog.application.ConsultElectionCatalogUseCase;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConsultElectionCatalogUseCaseTest {
  @Mock private IElectionRepository electionRepository;
  @Mock private IPartyRepository partyRepository;
  @Mock private ICandidacyRepository candidacyRepository;

  @InjectMocks
  private ConsultElectionCatalogUseCase useCase;

  @Test
  void publicCatalogShowsApprovedAndOwnEntriesWithRequestedPage() {
    PartyData approved = party(PoliticalState.APROBADO);
    PartyData ownPending = new PartyData(11L, 1L, ELECTION_CODE, "PAR-002", 7L, "Own Party", "OP",
        "logo-2", "document-2", "55551234", PoliticalState.PENDIENTE, EVALUATION_DATE, null);
    PartyData privatePending = new PartyData(12L, 1L, ELECTION_CODE, "PAR-003", 8L, "Private Party", "PP",
        "logo-3", "document-3", "55551234", PoliticalState.PENDIENTE, EVALUATION_DATE, null);
    CandidacyData approvedCandidacy = candidacy(PoliticalState.APROBADO);
    CandidacyData ownPendingCandidacy = new CandidacyData(21L, 1L, ELECTION_CODE, 10L, "PAR-001", 7L,
        "1234567890124", com.sa.elecciones.elections.domain.PublicOffice.PRESIDENCIA, null,
        "photo-2", "legal-2", PoliticalState.PENDIENTE, EVALUATION_DATE, null);
    CandidacyData privateCandidacy = new CandidacyData(22L, 1L, ELECTION_CODE, 10L, "PAR-001", 8L,
        "1234567890125", com.sa.elecciones.elections.domain.PublicOffice.PRESIDENCIA, null,
        "photo-3", "legal-3", PoliticalState.PENDIENTE, EVALUATION_DATE, null);
    when(electionRepository.findElectionByCode(ELECTION_CODE)).thenReturn(Optional.of(election(
        com.sa.elecciones.elections.domain.ElectionState.CONFIGURACION)));
    when(partyRepository.findPartiesByElectionCode(ELECTION_CODE)).thenReturn(List.of(approved, ownPending, privatePending));
    when(candidacyRepository.findCandidaciesByElectionCode(ELECTION_CODE))
        .thenReturn(List.of(approvedCandidacy, ownPendingCandidacy, privateCandidacy));

    com.sa.elecciones.elections.features.consultcatalog.application.ConsultElectionCatalogResult result =
        useCase.execute(new ConsultElectionCatalogQuery(ELECTION_CODE, null, null, null, 1, 1, 7L, List.of()));

    assertEquals(2, result.catalog().parties().totalElements());
    assertEquals("Own Party", result.catalog().parties().content().get(0).name());
    assertEquals(2, result.catalog().candidacies().totalElements());
    assertEquals(1, result.catalog().candidacies().content().size());
  }

  @Test
  void invalidPageSizeIsRejected() {
    when(electionRepository.findElectionByCode(ELECTION_CODE)).thenReturn(Optional.of(election(
        com.sa.elecciones.elections.domain.ElectionState.CONFIGURACION)));

    assertThrows(IllegalArgumentException.class,
        () -> useCase.execute(new ConsultElectionCatalogQuery(ELECTION_CODE, null, null, null,
            0, 101, null, List.of())));
  }

  @Test
  void missingElectionIsReportedBeforeQueryingRepositories() {
    when(electionRepository.findElectionByCode(ELECTION_CODE)).thenReturn(Optional.empty());

    assertThrows(ElectionNotFoundException.class,
        () -> useCase.execute(new ConsultElectionCatalogQuery(ELECTION_CODE, null, null, null,
            0, 20, null, List.of())));
  }
}

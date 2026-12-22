package com.sa.elecciones.elections;

import static com.sa.elecciones.elections.ElectionTestFixtures.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.sa.elecciones.elections.application.model.CandidacyData;
import com.sa.elecciones.elections.application.model.ElectionData;
import com.sa.elecciones.elections.application.model.PartyData;
import com.sa.elecciones.elections.application.model.UploadedFile;
import com.sa.elecciones.elections.application.port.out.ICandidacyRepository;
import com.sa.elecciones.elections.application.port.out.IElectionRepository;
import com.sa.elecciones.elections.application.port.out.IFileStorage;
import com.sa.elecciones.elections.application.port.out.IPartyRepository;
import com.sa.elecciones.elections.application.port.out.IPollingStationRepository;
import com.sa.elecciones.elections.domain.ElectionState;
import com.sa.elecciones.elections.domain.PoliticalState;
import com.sa.elecciones.elections.domain.PublicOffice;
import com.sa.elecciones.elections.features.registercandidacy.application.RegisterCandidacyCommand;
import com.sa.elecciones.elections.features.registercandidacy.application.RegisterCandidacyResult;
import com.sa.elecciones.elections.features.registercandidacy.application.RegisterCandidacyUseCase;
import com.sa.elecciones.integrations.renap.api.Citizen;
import com.sa.elecciones.integrations.renap.api.IRenap;
import com.sa.elecciones.territories.application.api.ITerritoryService;
import com.sa.elecciones.users.application.api.IUserLookUp;
import com.sa.elecciones.users.application.model.UserModel;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RegisterCandidacyUseCaseTest {
  private static final String CANDIDATE_CUI = "1234567890123";
  private static final String REPRESENTATIVE_CUI = "9876543210987";

  @Mock private IElectionRepository electionRepository;
  @Mock private IPartyRepository partyRepository;
  @Mock private ICandidacyRepository candidacyRepository;
  @Mock private ITerritoryService territoryService;
  @Mock private IRenap renap;
  @Mock private IFileStorage fileStorage;
  @Mock private IPollingStationRepository stationRepository;
  @Mock private IUserLookUp userLookUp;

  @InjectMocks
  private RegisterCandidacyUseCase useCase;

  @BeforeEach
  void setUp() {
    lenient().when(electionRepository.findElectionByCode(ELECTION_CODE))
        .thenReturn(Optional.of(election(ElectionState.CONFIGURACION)));
    lenient().when(userLookUp.findById(7L)).thenReturn(Optional.of(new UserModel(7L, REPRESENTATIVE_CUI,
        true, "representante@example.com", LocalDate.of(1985, 5, 5))));
    lenient().when(partyRepository.findPartyById(10L)).thenReturn(Optional.of(party(PoliticalState.APROBADO)));
    lenient().when(renap.findCitizenByCui(CANDIDATE_CUI)).thenReturn(Optional.of(new Citizen(CANDIDATE_CUI,
        "Ana", "Lopez", LocalDate.of(1980, 1, 1), "01", "0101", true, EVALUATION_DATE)));
    lenient().when(candidacyRepository.existsActiveCandidate(1L, CANDIDATE_CUI, null)).thenReturn(false);
    lenient().when(candidacyRepository.existsActiveOffice(1L, 10L, PublicOffice.PRESIDENCIA, null, null))
        .thenReturn(false);
    lenient().when(fileStorage.store(anyString(), any(UploadedFile.class), anyBoolean()))
        .thenReturn("photo-file", "legal-file");
    lenient().when(candidacyRepository.saveCandidacy(any(CandidacyData.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));
  }

  @Test
  void registrationUsesEvaluationDateAndAcceptsEligibleCitizen() {
    RegisterCandidacyCommand command = command(EVALUATION_DATE);

    RegisterCandidacyResult result = useCase.execute(command);

    ArgumentCaptor<CandidacyData> captor = ArgumentCaptor.forClass(CandidacyData.class);
    verify(candidacyRepository).saveCandidacy(captor.capture());
    assertEquals(EVALUATION_DATE, result.candidacy().createdAt());
    assertEquals(PoliticalState.PENDIENTE, captor.getValue().state());
    assertEquals("photo-file", captor.getValue().photoFileId());
    verify(renap).findCitizenByCui(CANDIDATE_CUI);
  }

  @Test
  void registrationAtCandidacyDeadlineIsRejectedBeforeExternalCalls() {
    assertThrows(com.sa.elecciones.elections.application.exception.ElectionConflictException.class,
        () -> useCase.execute(command(CANDIDACY_DEADLINE)));

    verify(partyRepository, never()).findPartyById(10L);
    verify(renap, never()).findCitizenByCui(anyString());
    verify(fileStorage, never()).store(anyString(), any(UploadedFile.class), anyBoolean());
    verify(candidacyRepository, never()).saveCandidacy(any(CandidacyData.class));
  }

  @Test
  void representativeCannotRegisterThemselvesAsCandidate() {
    when(userLookUp.findById(7L)).thenReturn(Optional.of(new UserModel(7L, CANDIDATE_CUI, true,
        "representante@example.com", LocalDate.of(1985, 5, 5))));

    assertThrows(com.sa.elecciones.elections.application.exception.ElectionConflictException.class,
        () -> useCase.execute(command(EVALUATION_DATE)));

    verify(renap, never()).findCitizenByCui(anyString());
    verify(fileStorage, never()).store(anyString(), any(UploadedFile.class), anyBoolean());
    verify(candidacyRepository, never()).saveCandidacy(any(CandidacyData.class));
  }

  private RegisterCandidacyCommand command(java.time.OffsetDateTime evaluationDate) {
    return new RegisterCandidacyCommand(ELECTION_CODE, 7L, 10L, CANDIDATE_CUI,
        PublicOffice.PRESIDENCIA, null, png(), pdf(), evaluationDate);
  }
}

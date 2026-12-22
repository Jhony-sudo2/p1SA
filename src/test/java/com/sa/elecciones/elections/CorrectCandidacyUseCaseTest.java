package com.sa.elecciones.elections;

import static com.sa.elecciones.elections.ElectionTestFixtures.*;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.sa.elecciones.elections.application.exception.ElectionForbiddenException;
import com.sa.elecciones.elections.application.model.CandidacyData;
import com.sa.elecciones.elections.application.model.ReviewHistoryData;
import com.sa.elecciones.elections.application.model.UploadedFile;
import com.sa.elecciones.elections.application.port.out.ICandidacyRepository;
import com.sa.elecciones.elections.application.port.out.IElectionRepository;
import com.sa.elecciones.elections.application.port.out.IFileStorage;
import com.sa.elecciones.elections.application.port.out.IPollingStationRepository;
import com.sa.elecciones.elections.application.port.out.IReviewHistoryRepository;
import com.sa.elecciones.elections.domain.ElectionState;
import com.sa.elecciones.elections.domain.PoliticalState;
import com.sa.elecciones.elections.domain.PublicOffice;
import com.sa.elecciones.elections.features.correctcandidacy.application.CorrectCandidacyCommand;
import com.sa.elecciones.elections.features.correctcandidacy.application.CorrectCandidacyResult;
import com.sa.elecciones.elections.features.correctcandidacy.application.CorrectCandidacyUseCase;
import com.sa.elecciones.integrations.renap.api.Citizen;
import com.sa.elecciones.integrations.renap.api.IRenap;
import com.sa.elecciones.territories.application.api.ITerritoryService;
import com.sa.elecciones.users.application.api.IUserLookUp;
import com.sa.elecciones.users.application.model.UserModel;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CorrectCandidacyUseCaseTest {
  private static final String CANDIDATE_CUI = "1234567890123";
  @Mock private ICandidacyRepository candidacyRepository;
  @Mock private IElectionRepository electionRepository;
  @Mock private IReviewHistoryRepository historyRepository;
  @Mock private IFileStorage fileStorage;
  @Mock private IRenap renap;
  @Mock private ITerritoryService territoryService;
  @Mock private IPollingStationRepository stationRepository;
  @Mock private IUserLookUp userLookUp;

  @InjectMocks
  private CorrectCandidacyUseCase useCase;

  @Test
  void observedCandidacyCanBeCorrectedBeforeItsDeadline() {
    when(candidacyRepository.findCandidacyById(20L))
        .thenReturn(Optional.of(candidacy(PoliticalState.OBSERVADO)));
    when(electionRepository.findElectionById(1L)).thenReturn(Optional.of(election(ElectionState.CONFIGURACION)));
    when(userLookUp.findById(7L)).thenReturn(Optional.of(new UserModel(7L, "9876543210987", true,
        "representante@example.com", LocalDate.of(1985, 5, 5))));
    when(renap.findCitizenByCui(CANDIDATE_CUI)).thenReturn(Optional.of(new Citizen(CANDIDATE_CUI,
        "Ana", "Lopez", LocalDate.of(1980, 1, 1), "01", "0101", true, EVALUATION_DATE)));
    when(candidacyRepository.existsActiveCandidate(1L, CANDIDATE_CUI, 20L)).thenReturn(false);
    when(candidacyRepository.existsActiveOffice(1L, 10L, PublicOffice.PRESIDENCIA, null, 20L))
        .thenReturn(false);
    when(fileStorage.store(anyString(), any(UploadedFile.class), anyBoolean()))
        .thenReturn("new-photo", "new-legal-document");
    when(candidacyRepository.saveCandidacy(any(CandidacyData.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));
    when(historyRepository.saveReviewHistory(any(ReviewHistoryData.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));
    CorrectCandidacyCommand command = new CorrectCandidacyCommand(20L, 7L, CANDIDATE_CUI,
        PublicOffice.PRESIDENCIA, null, png(), pdf(), EVALUATION_DATE);

    CorrectCandidacyResult result = useCase.execute(command);

    assertEquals(PoliticalState.PENDIENTE, result.candidacy().state());
    assertEquals(EVALUATION_DATE, result.candidacy().updatedAt());
    assertEquals("new-photo", result.candidacy().photoFileId());
    verify(historyRepository).saveReviewHistory(any(ReviewHistoryData.class));
    verify(fileStorage).delete("photo-1");
    verify(fileStorage).delete("legal-1");
  }

  @Test
  void onlyTheOwningRepresentativeCanCorrectCandidacyData() {
    when(candidacyRepository.findCandidacyById(20L))
        .thenReturn(Optional.of(candidacy(PoliticalState.OBSERVADO)));
    CorrectCandidacyCommand command = new CorrectCandidacyCommand(20L, 999L, "1234567890123",
        PublicOffice.PRESIDENCIA, null, png(), pdf(), EVALUATION_DATE);

    assertThrows(ElectionForbiddenException.class, () -> useCase.execute(command));

    verify(electionRepository, never()).findElectionById(any());
    verify(candidacyRepository, never()).saveCandidacy(any(CandidacyData.class));
    verify(fileStorage, never()).store(anyString(), any(UploadedFile.class), anyBoolean());
    verify(renap, never()).findCitizenByCui(anyString());
  }

  @Test
  void correctionAtCandidacyDeadlineIsRejectedBeforeRenapOrSaving() {
    when(candidacyRepository.findCandidacyById(20L))
        .thenReturn(Optional.of(candidacy(PoliticalState.OBSERVADO)));
    when(electionRepository.findElectionById(1L)).thenReturn(Optional.of(election(ElectionState.CONFIGURACION)));
    CorrectCandidacyCommand command = new CorrectCandidacyCommand(20L, 7L, CANDIDATE_CUI,
        PublicOffice.PRESIDENCIA, null, png(), pdf(), CANDIDACY_DEADLINE);

    assertThrows(com.sa.elecciones.elections.application.exception.ElectionConflictException.class,
        () -> useCase.execute(command));

    verify(renap, never()).findCitizenByCui(anyString());
    verify(candidacyRepository, never()).saveCandidacy(any(CandidacyData.class));
    verify(fileStorage, never()).store(anyString(), any(UploadedFile.class), anyBoolean());
  }

  @Test
  void correctionCannotReplaceCandidateWithTheRepresentative() {
    when(candidacyRepository.findCandidacyById(20L))
        .thenReturn(Optional.of(candidacy(PoliticalState.OBSERVADO)));
    when(electionRepository.findElectionById(1L)).thenReturn(Optional.of(election(ElectionState.CONFIGURACION)));
    when(userLookUp.findById(7L)).thenReturn(Optional.of(new UserModel(7L, CANDIDATE_CUI, true,
        "representante@example.com", LocalDate.of(1985, 5, 5))));
    CorrectCandidacyCommand command = new CorrectCandidacyCommand(20L, 7L, CANDIDATE_CUI,
        PublicOffice.PRESIDENCIA, null, png(), pdf(), EVALUATION_DATE);

    assertThrows(com.sa.elecciones.elections.application.exception.ElectionConflictException.class,
        () -> useCase.execute(command));

    verify(renap, never()).findCitizenByCui(anyString());
    verify(candidacyRepository, never()).saveCandidacy(any(CandidacyData.class));
    verify(fileStorage, never()).store(anyString(), any(UploadedFile.class), anyBoolean());
  }
}

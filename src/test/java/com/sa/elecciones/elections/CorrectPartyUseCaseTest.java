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
import com.sa.elecciones.elections.application.model.ElectionData;
import com.sa.elecciones.elections.application.model.PartyData;
import com.sa.elecciones.elections.application.model.ReviewHistoryData;
import com.sa.elecciones.elections.application.model.UploadedFile;
import com.sa.elecciones.elections.application.port.out.IFileStorage;
import com.sa.elecciones.elections.application.port.out.IElectionRepository;
import com.sa.elecciones.elections.application.port.out.IPartyRepository;
import com.sa.elecciones.elections.application.port.out.IReviewHistoryRepository;
import com.sa.elecciones.elections.domain.ElectionState;
import com.sa.elecciones.elections.domain.PoliticalState;
import com.sa.elecciones.elections.features.correctparty.application.CorrectPartyCommand;
import com.sa.elecciones.elections.features.correctparty.application.CorrectPartyResult;
import com.sa.elecciones.elections.features.correctparty.application.CorrectPartyUseCase;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CorrectPartyUseCaseTest {
  @Mock private IPartyRepository partyRepository;
  @Mock private IReviewHistoryRepository historyRepository;
  @Mock private IFileStorage fileStorage;
  @Mock private IElectionRepository electionRepository;

  @InjectMocks
  private CorrectPartyUseCase useCase;

  @Test
  void observedPartyCanBeCorrectedBeforeItsDeadline() {
    when(partyRepository.findPartyById(10L)).thenReturn(Optional.of(party(PoliticalState.OBSERVADO)));
    when(electionRepository.findElectionById(1L)).thenReturn(Optional.of(election(ElectionState.CONFIGURACION)));
    when(partyRepository.existsActiveName(ELECTION_CODE, "Corrected Party", 10L)).thenReturn(false);
    when(partyRepository.existsActiveAcronym(ELECTION_CODE, "CP", 10L)).thenReturn(false);
    when(partyRepository.existsActiveRepresentative(ELECTION_CODE, 7L, 10L)).thenReturn(false);
    when(fileStorage.store(anyString(), any(UploadedFile.class), anyBoolean()))
        .thenReturn("new-logo", "new-document");
    when(partyRepository.saveParty(any(PartyData.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));
    when(historyRepository.saveReviewHistory(any(ReviewHistoryData.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));
    CorrectPartyCommand command = new CorrectPartyCommand(10L, 7L, "Corrected Party", "CP",
        "55559876", png(), pdf(), EVALUATION_DATE);

    CorrectPartyResult result = useCase.execute(command);

    assertEquals(PoliticalState.PENDIENTE, result.party().state());
    assertEquals(EVALUATION_DATE, result.party().updatedAt());
    assertEquals("new-logo", result.party().logoFileId());
    verify(historyRepository).saveReviewHistory(any(ReviewHistoryData.class));
    verify(fileStorage).delete("logo-1");
    verify(fileStorage).delete("document-1");
  }

  @Test
  void onlyTheOwningRepresentativeCanCorrectPartyData() {
    when(partyRepository.findPartyById(10L)).thenReturn(Optional.of(party(PoliticalState.OBSERVADO)));
    CorrectPartyCommand command = new CorrectPartyCommand(10L, 999L, "Updated Party", "UP",
        "55551234", png(), pdf(), EVALUATION_DATE);

    assertThrows(ElectionForbiddenException.class, () -> useCase.execute(command));

    verify(electionRepository, never()).findElectionById(1L);
    verify(partyRepository, never()).saveParty(any(PartyData.class));
    verify(fileStorage, never()).store(anyString(), any(UploadedFile.class), anyBoolean());
  }

  @Test
  void correctionAtPartyDeadlineIsRejectedBeforeSaving() {
    when(partyRepository.findPartyById(10L)).thenReturn(Optional.of(party(PoliticalState.OBSERVADO)));
    when(electionRepository.findElectionById(1L)).thenReturn(Optional.of(election(ElectionState.CONFIGURACION)));
    CorrectPartyCommand command = new CorrectPartyCommand(10L, 7L, "Corrected Party", "CP",
        "55559876", png(), pdf(), PARTY_DEADLINE);

    assertThrows(com.sa.elecciones.elections.application.exception.ElectionConflictException.class,
        () -> useCase.execute(command));

    verify(partyRepository, never()).saveParty(any(PartyData.class));
    verify(fileStorage, never()).store(anyString(), any(UploadedFile.class), anyBoolean());
  }
}

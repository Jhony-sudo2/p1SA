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

import com.sa.elecciones.elections.application.exception.ElectionConflictException;
import com.sa.elecciones.elections.application.model.ElectionData;
import com.sa.elecciones.elections.application.model.PartyData;
import com.sa.elecciones.elections.application.model.UploadedFile;
import com.sa.elecciones.elections.application.port.out.IElectionRepository;
import com.sa.elecciones.elections.application.port.out.IFileStorage;
import com.sa.elecciones.elections.application.port.out.IPartyRepository;
import com.sa.elecciones.elections.domain.ElectionState;
import com.sa.elecciones.elections.domain.PoliticalState;
import com.sa.elecciones.elections.features.registerparty.application.RegisterPartyCommand;
import com.sa.elecciones.elections.features.registerparty.application.RegisterPartyResult;
import com.sa.elecciones.elections.features.registerparty.application.RegisterPartyUseCase;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RegisterPartyUseCaseTest {
  @Mock private IElectionRepository electionRepository;
  @Mock private IPartyRepository partyRepository;
  @Mock private IFileStorage fileStorage;

  @InjectMocks
  private RegisterPartyUseCase useCase;

  @BeforeEach
  void setUp() {
    lenient().when(electionRepository.findElectionByCode(ELECTION_CODE))
        .thenReturn(Optional.of(election(ElectionState.CONFIGURACION)));
    lenient().when(partyRepository.existsActiveName(ELECTION_CODE, "Partido Nuevo", null)).thenReturn(false);
    lenient().when(partyRepository.existsActiveAcronym(ELECTION_CODE, "PN", null)).thenReturn(false);
    lenient().when(partyRepository.existsActiveRepresentative(ELECTION_CODE, 7L, null)).thenReturn(false);
    lenient().when(fileStorage.store(anyString(), any(UploadedFile.class), anyBoolean()))
        .thenReturn("logo-file", "document-file");
    lenient().when(partyRepository.saveParty(any(PartyData.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));
  }

  @Test
  void registrationUsesEvaluationDateAndStoresFiles() {
    RegisterPartyCommand command = command(EVALUATION_DATE);

    RegisterPartyResult result = useCase.execute(command);

    ArgumentCaptor<PartyData> captor = ArgumentCaptor.forClass(PartyData.class);
    verify(partyRepository).saveParty(captor.capture());
    assertEquals(EVALUATION_DATE, result.party().createdAt());
    assertEquals(EVALUATION_DATE, captor.getValue().createdAt());
    assertEquals(PoliticalState.PENDIENTE, captor.getValue().state());
    verify(fileStorage).store("parties/logos", command.logo(), false);
    verify(fileStorage).store("parties/documents", command.documentation(), false);
  }

  @Test
  void registrationAtDeadlineIsRejectedWithoutWritingFiles() {
    assertThrows(ElectionConflictException.class,
        () -> useCase.execute(command(PARTY_DEADLINE)));

    verify(fileStorage, never()).store(anyString(), any(UploadedFile.class), anyBoolean());
    verify(partyRepository, never()).saveParty(any(PartyData.class));
  }

  private RegisterPartyCommand command(java.time.OffsetDateTime evaluationDate) {
    return new RegisterPartyCommand(ELECTION_CODE, 7L, "Partido Nuevo", "PN", "55551234",
        png(), pdf(), evaluationDate);
  }
}

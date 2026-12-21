package com.sa.elecciones.elections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.sa.elecciones.elections.application.exception.ElectionForbiddenException;
import com.sa.elecciones.elections.application.model.PartyData;
import com.sa.elecciones.elections.application.model.StoredFileData;
import com.sa.elecciones.elections.application.port.out.ICandidacyRepository;
import com.sa.elecciones.elections.application.port.out.IPartyRepository;
import com.sa.elecciones.elections.domain.PoliticalState;
import com.sa.elecciones.elections.features.downloadfile.application.DownloadFileQuery;
import com.sa.elecciones.elections.features.downloadfile.application.DownloadFileUseCase;
import com.sa.elecciones.elections.features.downloadfile.application.port.out.IDownloadFileStorage;
import java.time.OffsetDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DownloadFileUseCaseTest {
  @Mock private IDownloadFileStorage fileStorage;
  @Mock private IPartyRepository partyRepository;
  @Mock private ICandidacyRepository candidacyRepository;

  @InjectMocks private DownloadFileUseCase useCase;

  @Test
  void publicRequestReadsOnlyPublicBucket() {
    StoredFileData file = new StoredFileData("logo.png", "image/png", new byte[] {1});
    when(fileStorage.readPublic("parties/logo.png")).thenReturn(file);

    StoredFileData result = useCase.execute(
        new DownloadFileQuery("parties/logo.png", null, List.of(), true)).file();

    assertEquals("logo.png", result.fileName());
    verify(fileStorage).readPublic("parties/logo.png");
    verify(fileStorage, never()).read("parties/logo.png");
  }

  @Test
  void representativeCanReadPrivateDocumentFromOwnedParty() {
    when(partyRepository.findPartiesByOwner(9L)).thenReturn(List.of(party(9L, "parties/docs/legal.pdf")));
    when(fileStorage.read("parties/docs/legal.pdf"))
        .thenReturn(new StoredFileData("legal.pdf", "application/pdf", new byte[] {2}));

    StoredFileData result = useCase.execute(
        new DownloadFileQuery("parties/docs/legal.pdf", 9L, List.of("ROLE_USER"), false)).file();

    assertEquals("legal.pdf", result.fileName());
  }

  @Test
  void representativeCannotReadOtherPartyPrivateDocument() {
    when(partyRepository.findPartiesByOwner(9L)).thenReturn(List.of(party(9L, "another-party.pdf")));
    when(candidacyRepository.findCandidaciesByOwner(9L)).thenReturn(List.of());

    assertThrows(ElectionForbiddenException.class, () -> useCase.execute(
        new DownloadFileQuery("private-document.pdf", 9L, List.of("ROLE_USER"), false)));

    verify(fileStorage, never()).read("private-document.pdf");
  }

  @Test
  void reviewerCanReadAnyPrivateDocument() {
    when(fileStorage.read("private-document.pdf"))
        .thenReturn(new StoredFileData("private-document.pdf", "application/pdf", new byte[] {3}));

    StoredFileData result = useCase.execute(
        new DownloadFileQuery("private-document.pdf", 4L, List.of("ROLE_REVIEWER"), false)).file();

    assertEquals("private-document.pdf", result.fileName());
    verify(partyRepository, never()).findPartiesByOwner(4L);
  }

  @Test
  void authenticatedUserWithoutIdCannotReadPrivateDocument() {
    assertThrows(ElectionForbiddenException.class, () -> useCase.execute(
        new DownloadFileQuery("private-document.pdf", null, List.of("ROLE_USER"), false)));

    verify(partyRepository, never()).findPartiesByOwner(null);
    verify(fileStorage, never()).read("private-document.pdf");
  }

  private PartyData party(Long ownerId, String documentationId) {
    return new PartyData(
        1L, 2L, "ELEC-1", "PARTY-1", ownerId, "Partido", "P", "logo.png", documentationId,
        "12345678", PoliticalState.PENDIENTE, OffsetDateTime.now(), null);
  }
}

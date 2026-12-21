package com.sa.elecciones.elections.features.downloadfile.application;

import com.sa.elecciones.elections.application.exception.ElectionForbiddenException;
import com.sa.elecciones.elections.application.model.StoredFileData;
import com.sa.elecciones.elections.application.port.out.ICandidacyRepository;
import com.sa.elecciones.elections.application.port.out.IPartyRepository;
import com.sa.elecciones.elections.features.downloadfile.application.port.out.IDownloadFileStorage;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class DownloadFileUseCase {
  private static final String ROLE_ADMIN = "ROLE_ADMIN";
  private static final String ROLE_REVIEWER = "ROLE_REVIEWER";

  private final IDownloadFileStorage fileStorage;
  private final IPartyRepository partyRepository;
  private final ICandidacyRepository candidacyRepository;

  public DownloadFileUseCase(
      IDownloadFileStorage fileStorage,
      IPartyRepository partyRepository,
      ICandidacyRepository candidacyRepository) {
    this.fileStorage = fileStorage;
    this.partyRepository = partyRepository;
    this.candidacyRepository = candidacyRepository;
  }

  public DownloadFileResult execute(DownloadFileQuery query) {
    StoredFileData file;
    if (query.publicFile()) {
      file = fileStorage.readPublic(query.fileId());
    } else {
      requirePrivateAccess(query.fileId(), query.userId(), query.roles());
      file = fileStorage.read(query.fileId());
    }
    return new DownloadFileResult(file);
  }

  private void requirePrivateAccess(String fileId, Long userId, List<String> roles) {
    if (roles.contains(ROLE_ADMIN) || roles.contains(ROLE_REVIEWER)) {
      return;
    }
    if (userId == null) {
      throw new ElectionForbiddenException("User cannot access this file");
    }
    boolean isPartyRepresentative = partyRepository.findPartiesByOwner(userId).stream()
        .anyMatch(party -> fileId.equals(party.logoFileId())
            || fileId.equals(party.documentationFileId()));
    boolean isCandidacyRepresentative = candidacyRepository.findCandidaciesByOwner(userId).stream()
        .anyMatch(candidacy -> fileId.equals(candidacy.photoFileId())
            || fileId.equals(candidacy.legalDocumentFileId()));
    if (!isPartyRepresentative && !isCandidacyRepresentative) {
      throw new ElectionForbiddenException("User cannot access this file");
    }
  }
}

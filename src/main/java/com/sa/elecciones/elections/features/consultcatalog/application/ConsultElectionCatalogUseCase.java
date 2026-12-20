package com.sa.elecciones.elections.features.consultcatalog.application;

import com.sa.elecciones.elections.application.exception.ElectionNotFoundException;
import com.sa.elecciones.elections.application.model.CandidacyData;
import com.sa.elecciones.elections.application.model.ElectionCatalogData;
import com.sa.elecciones.elections.application.model.PageData;
import com.sa.elecciones.elections.application.model.PartyData;
import com.sa.elecciones.elections.application.port.out.ICandidacyRepository;
import com.sa.elecciones.elections.application.port.out.IElectionRepository;
import com.sa.elecciones.elections.application.port.out.IPartyRepository;
import com.sa.elecciones.elections.domain.PoliticalState;
import com.sa.elecciones.elections.domain.PublicOffice;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ConsultElectionCatalogUseCase {
  private final IElectionRepository electionRepository;
  private final IPartyRepository partyRepository;
  private final ICandidacyRepository candidacyRepository;

  public ConsultElectionCatalogUseCase(IElectionRepository electionRepository,
      IPartyRepository partyRepository, ICandidacyRepository candidacyRepository) {
    this.electionRepository = electionRepository;
    this.partyRepository = partyRepository;
    this.candidacyRepository = candidacyRepository;
  }

  @Transactional(readOnly = true)
  public ConsultElectionCatalogResult execute(ConsultElectionCatalogQuery query) {
    if (electionRepository.findElectionByCode(query.electionCode()).isEmpty()) {
      throw new ElectionNotFoundException("Election not found");
    }
    validatePage(query.page(), query.size());
    PoliticalState state = query.state() == null || query.state().isBlank()
        ? null : PoliticalState.valueOf(query.state().trim().toUpperCase(Locale.ROOT));
    PublicOffice office = query.office() == null || query.office().isBlank()
        ? null : PublicOffice.valueOf(query.office().trim().toUpperCase(Locale.ROOT));
    boolean privileged = query.roles().contains("ROLE_ADMIN") || query.roles().contains("ROLE_REVIEWER");
    List<PartyData> parties = partyRepository.findPartiesByElectionCode(query.electionCode()).stream()
        .filter(party -> privileged || party.state() == PoliticalState.APROBADO
            || query.userId() != null && party.createdByUserId().equals(query.userId()))
        .filter(party -> state == null || party.state() == state)
        .toList();
    List<CandidacyData> candidacies = candidacyRepository.findCandidaciesByElectionCode(query.electionCode()).stream()
        .filter(candidacy -> privileged || candidacy.state() == PoliticalState.APROBADO
            || query.userId() != null && candidacy.createdByUserId().equals(query.userId()))
        .filter(candidacy -> state == null || candidacy.state() == state)
        .filter(candidacy -> office == null || candidacy.publicOffice() == office)
        .filter(candidacy -> query.municipalityCode() == null || query.municipalityCode().isBlank()
            || query.municipalityCode().equals(candidacy.municipalityCode()))
        .toList();
    return new ConsultElectionCatalogResult(new ElectionCatalogData(
        page(parties, query.page(), query.size()), page(candidacies, query.page(), query.size())));
  }

  private void validatePage(int page, int size) {
    if (page < 0 || size < 1 || size > 100) {
      throw new IllegalArgumentException("Page must be non-negative and size must be between 1 and 100");
    }
  }

  private <T> PageData<T> page(List<T> values, int page, int size) {
    long start = (long) page * size;
    if (start >= values.size()) {
      return new PageData<>(List.of(), page, size, values.size());
    }
    int fromIndex = Math.toIntExact(start);
    int toIndex = Math.min(fromIndex + size, values.size());
    return new PageData<>(values.subList(fromIndex, toIndex), page, size, values.size());
  }
}

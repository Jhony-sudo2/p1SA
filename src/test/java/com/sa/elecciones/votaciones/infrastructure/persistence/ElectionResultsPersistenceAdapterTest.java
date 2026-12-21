package com.sa.elecciones.votaciones.infrastructure.persistence;

import static com.sa.elecciones.votaciones.VotacionesTestFixtures.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.sa.elecciones.elections.domain.PublicOffice;
import com.sa.elecciones.votaciones.application.model.ElectionResultData;
import com.sa.elecciones.votaciones.application.model.ElectionResultDetailData;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ElectionResultsPersistenceAdapterTest {
  @Mock private ElectionResultJpaRepository results;

  @Test
  void mapsResultAndDetailsToJpaEntitiesAndBack() {
    ElectionResultsPersistenceAdapter adapter = new ElectionResultsPersistenceAdapter(results);
    ElectionResultData data = new ElectionResultData(
        null, ELECTION_ID, PublicOffice.PRESIDENCIA, "NACIONAL", "NACIONAL",
        1L, new BigDecimal("25.00"), 4L, "SIN_PUBLICAR", VOTE_DATE, null,
        List.of(new ElectionResultDetailData(201L, 3L, new BigDecimal("75.00"))));
    when(results.saveAll(any())).thenAnswer(invocation -> {
      Iterable<ElectionResultJpaEntity> entities = invocation.getArgument(0);
      List<ElectionResultJpaEntity> persisted = new ArrayList<>();
      entities.forEach(persisted::add);
      return persisted;
    });

    List<ElectionResultData> saved = adapter.saveCalculatedResults(List.of(data));

    assertEquals(1, saved.size());
    assertEquals(PublicOffice.PRESIDENCIA, saved.get(0).publicOffice());
    assertEquals(201L, saved.get(0).details().get(0).candidacyId());
    assertEquals(new BigDecimal("75.00"), saved.get(0).details().get(0).percentage());
    ArgumentCaptor<Iterable<ElectionResultJpaEntity>> captor = ArgumentCaptor.forClass(Iterable.class);
    verify(results).saveAll(captor.capture());
    ElectionResultJpaEntity entity = captor.getValue().iterator().next();
    assertEquals("SIN_PUBLICAR", entity.getPublicationState());
    assertEquals(1, entity.getDetails().size());
    assertEquals(201L, entity.getDetails().get(0).getCandidacyId());
  }

  @Test
  void performsConditionalPublicationTransitions() {
    ElectionResultsPersistenceAdapter adapter = new ElectionResultsPersistenceAdapter(results);
    when(results.updatePublicationState(ELECTION_ID, "SIN_PUBLICAR", "PRELIMINAR", VOTE_DATE))
        .thenReturn(4);
    when(results.updatePublicationState(ELECTION_ID, "PRELIMINAR", "DEFINITIVO", VOTE_DATE))
        .thenReturn(4);

    assertEquals(4, adapter.publishPreliminaryResults(ELECTION_ID, VOTE_DATE));
    assertEquals(4, adapter.publishFinalResults(ELECTION_ID, VOTE_DATE));
    verify(results).updatePublicationState(ELECTION_ID, "SIN_PUBLICAR", "PRELIMINAR", VOTE_DATE);
    verify(results).updatePublicationState(ELECTION_ID, "PRELIMINAR", "DEFINITIVO", VOTE_DATE);
  }
}

package com.sa.elecciones.votaciones.infrastructure.persistence;

import static com.sa.elecciones.votaciones.VotacionesTestFixtures.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.sa.elecciones.votaciones.application.api.ElectoralRegistrationCreatedEvent;
import com.sa.elecciones.votaciones.application.model.RegisterElectoralData;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

@ExtendWith(MockitoExtension.class)
class ElectoralRegistrationAdapterTest {
  @Mock private ElectoralRegistrationJpaRepository registrations;
  @Mock private ApplicationEventPublisher eventPublisher;
  @InjectMocks private ElectoralRegistrationAdapter adapter;

  @Test
  void savesRegistrationAndPublishesCreatedEvent() {
    RegisterElectoralData data = registration();
    when(registrations.saveAndFlush(any(ElectoralRegistrationJpaEntity.class)))
        .thenAnswer(invocation -> {
          ElectoralRegistrationJpaEntity entity = invocation.getArgument(0);
          entity.setId(91L);
          return entity;
        });

    RegisterElectoralData saved = adapter.save(data);

    assertEquals(91L, saved.id());
    assertEquals(data.electionId(), saved.electionId());
    assertEquals(data.userId(), saved.userId());
    assertEquals(data.electoralTableId(), saved.electoralTableId());
    assertEquals(data.departmentCode(), saved.departmentCode());
    assertEquals(data.municipalityCode(), saved.municipalityCode());
    assertEquals(data.registeredAt(), saved.registeredAt());
    ArgumentCaptor<Object> eventCaptor = ArgumentCaptor.forClass(Object.class);
    verify(eventPublisher).publishEvent(eventCaptor.capture());
    assertEquals(new ElectoralRegistrationCreatedEvent(91L, ELECTION_ID, TABLE_ID),
        eventCaptor.getValue());
  }

  @Test
  void delegatesExistenceAndRegistrationQueries() {
    ElectoralRegistrationJpaEntity entity = entity(91L);
    when(registrations.existsByElectionIdAndUserId(ELECTION_ID, USER_ID)).thenReturn(true);
    when(registrations.findByElectionIdAndUserId(ELECTION_ID, USER_ID))
        .thenReturn(Optional.of(entity));
    when(registrations.findByElectionId(ELECTION_ID)).thenReturn(List.of(entity));

    assertTrue(adapter.existsByElectionIdAndUserId(ELECTION_ID, USER_ID));
    assertEquals(91L, adapter.findByElectionIdAndUserId(ELECTION_ID, USER_ID)
        .orElseThrow().id());
    assertEquals(1, adapter.findRegistrationsByElectionId(ELECTION_ID).size());
    when(registrations.findByElectionIdAndUserId(ELECTION_ID, 99L)).thenReturn(Optional.empty());
    assertFalse(adapter.findByElectionIdAndUserId(ELECTION_ID, 99L).isPresent());
  }

  private ElectoralRegistrationJpaEntity entity(Long id) {
    RegisterElectoralData data = registration();
    ElectoralRegistrationJpaEntity entity = new ElectoralRegistrationJpaEntity();
    entity.setId(id);
    entity.setElectionId(data.electionId());
    entity.setUserId(data.userId());
    entity.setElectoralTableId(data.electoralTableId());
    entity.setDepartmentCode(data.departmentCode());
    entity.setMunicipalityCode(data.municipalityCode());
    entity.setEnabledAtRegistration(data.enabledAtRegistration());
    entity.setRegisteredAt(data.registeredAt());
    return entity;
  }
}

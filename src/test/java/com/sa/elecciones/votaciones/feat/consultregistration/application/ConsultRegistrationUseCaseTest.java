package com.sa.elecciones.votaciones.feat.consultregistration.application;

import static com.sa.elecciones.votaciones.VotacionesTestFixtures.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.sa.elecciones.elections.application.api.IElection;
import com.sa.elecciones.votaciones.application.exception.VotacionesNotFoundException;
import com.sa.elecciones.votaciones.application.port.out.IRegistrationQueryRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConsultRegistrationUseCaseTest {
  @Mock private IRegistrationQueryRepository registrationRepository;
  @Mock private IElection electionService;
  @InjectMocks private ConsultRegistrationUseCase useCase;

  @Test
  void returnsTheAuthenticatedCitizensAssignmentAndLocation() {
    when(registrationRepository.findByElectionIdAndUserId(ELECTION_ID, USER_ID))
        .thenReturn(Optional.of(registration()));
    when(electionService.findElectionById(ELECTION_ID)).thenReturn(Optional.of(election(
        com.sa.elecciones.elections.domain.ElectionState.PROGRAMADA)));
    when(electionService.findTableById(TABLE_ID)).thenReturn(Optional.of(table()));
    when(electionService.findStationById(STATION_ID)).thenReturn(Optional.of(station()));

    ConsultRegistrationResult result = useCase.execute(
        new ConsultRegistrationQuery(ELECTION_ID, USER_ID));

    assertEquals("ELEC-2027", result.election().code());
    assertEquals("CENTRO-01", result.station().code());
    assertEquals("Avenida Central", result.station().address());
    assertEquals("MESA-40", result.table().code());
    assertEquals(REGISTERED_AT, result.registration().registeredAt());
    verify(registrationRepository).findByElectionIdAndUserId(ELECTION_ID, USER_ID);
  }

  @Test
  void returnsNotFoundWhenTheAuthenticatedCitizenIsNotRegistered() {
    when(registrationRepository.findByElectionIdAndUserId(ELECTION_ID, USER_ID))
        .thenReturn(Optional.empty());

    assertThrows(VotacionesNotFoundException.class,
        () -> useCase.execute(new ConsultRegistrationQuery(ELECTION_ID, USER_ID)));
  }
}

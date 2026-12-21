package com.sa.elecciones.votaciones.feat.registerelectoral.application;

import static com.sa.elecciones.votaciones.VotacionesTestFixtures.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.sa.elecciones.elections.application.api.IElection;
import com.sa.elecciones.elections.application.model.ElectoralTableData;
import com.sa.elecciones.elections.domain.ElectionState;
import com.sa.elecciones.integrations.renap.api.Citizen;
import com.sa.elecciones.integrations.renap.api.IRenap;
import com.sa.elecciones.users.application.api.IUserLookUp;
import com.sa.elecciones.users.application.model.UserModel;
import com.sa.elecciones.votaciones.application.api.ElectoralTableCapacityUnavailableException;
import com.sa.elecciones.votaciones.application.model.ElectoralRegistrationCompletedData;
import com.sa.elecciones.votaciones.application.model.RegisterElectoralData;
import com.sa.elecciones.votaciones.feat.registerelectoral.application.error.AlreadyRegisteredForElectionException;
import com.sa.elecciones.votaciones.feat.registerelectoral.application.error.TablesNotFoundException;
import com.sa.elecciones.votaciones.feat.registerelectoral.application.error.UserInvalidAgeException;
import com.sa.elecciones.votaciones.feat.registerelectoral.application.port.out.IRegisterElectoralNotificationPort;
import com.sa.elecciones.votaciones.feat.registerelectoral.application.port.out.IRegisterElectoralRepository;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RegisterElectoralUseCaseTest {
  private static final String CUI = "1234567890123";
  private static final LocalDate REQUEST_DATE = LocalDate.of(2027, 5, 10);
  private static final OffsetDateTime REGISTERED_AT =
      OffsetDateTime.parse("2027-05-10T00:00:00-06:00");

  @Mock private IUserLookUp userLookUp;
  @Mock private IRenap renapService;
  @Mock private IElection electionService;
  @Mock private IRegisterElectoralRepository repository;
  @Mock private IRegisterElectoralNotificationPort notificationPort;
  @InjectMocks private RegisterElectoralUseCase useCase;

  @Test
  void registersEligibleCitizenAndPublishesConfirmation() {
    givenEligibleCitizen();
    ElectoralTableData availableTable = table();
    RegisterElectoralData savedRegistration = new RegisterElectoralData(
        91L, ELECTION_ID, USER_ID, TABLE_ID, DEPARTMENT_CODE, MUNICIPALITY_CODE, true, REGISTERED_AT);
    when(electionService.findTablesByElectionIdAndMunicipalityCode(ELECTION_ID, MUNICIPALITY_CODE))
        .thenReturn(List.of(availableTable));
    when(repository.save(any(RegisterElectoralData.class))).thenReturn(savedRegistration);

    RegisterElectoralResult result = useCase.execute(
        new RegisterElectoralCommand(ELECTION_ID, USER_ID, REQUEST_DATE));

    assertEquals(91L, result.id());
    assertEquals(CUI, result.cui());
    assertEquals(TABLE_ID, result.assignedTableId());
    assertEquals(REGISTERED_AT.toLocalDate(), result.registeredAt());
    ArgumentCaptor<ElectoralRegistrationCompletedData> notificationCaptor =
        ArgumentCaptor.forClass(ElectoralRegistrationCompletedData.class);
    verify(notificationPort).publish(notificationCaptor.capture());
    assertEquals(USER_ID, notificationCaptor.getValue().recipientUserId());
    assertEquals("MESA-40", notificationCaptor.getValue().electoralTableCode());
  }

  @Test
  void retriesWithNextTableWhenAnotherRequestConsumesFirstTablesLastSeat() {
    givenEligibleCitizen();
    ElectoralTableData secondTable = table(41L, STATION_ID, 1);
    RegisterElectoralData savedRegistration = new RegisterElectoralData(
        92L, ELECTION_ID, USER_ID, 41L, DEPARTMENT_CODE, MUNICIPALITY_CODE, true, REGISTERED_AT);
    when(electionService.findTablesByElectionIdAndMunicipalityCode(ELECTION_ID, MUNICIPALITY_CODE))
        .thenReturn(List.of(table(), secondTable));
    when(repository.save(any(RegisterElectoralData.class)))
        .thenThrow(new ElectoralTableCapacityUnavailableException(TABLE_ID))
        .thenReturn(savedRegistration);

    RegisterElectoralResult result = useCase.execute(
        new RegisterElectoralCommand(ELECTION_ID, USER_ID, REQUEST_DATE));

    assertEquals(41L, result.assignedTableId());
    verify(repository, org.mockito.Mockito.times(2)).save(any(RegisterElectoralData.class));
  }

  @Test
  void rejectsCitizenAlreadyRegisteredForElection() {
    givenEligibleCitizen();
    when(repository.existsByElectionIdAndUserId(ELECTION_ID, USER_ID)).thenReturn(true);

    assertThrows(AlreadyRegisteredForElectionException.class,
        () -> useCase.execute(new RegisterElectoralCommand(ELECTION_ID, USER_ID, REQUEST_DATE)));

    verify(repository, never()).save(any(RegisterElectoralData.class));
    verify(notificationPort, never()).publish(any(ElectoralRegistrationCompletedData.class));
  }

  @Test
  void rejectsCitizenWhoWillBeUnderEighteenOnElectionDay() {
    when(electionService.findElectionById(ELECTION_ID))
        .thenReturn(Optional.of(election(ElectionState.PROGRAMADA)));
    when(userLookUp.findById(USER_ID))
        .thenReturn(Optional.of(new UserModel(USER_ID, CUI, true, "voter@example.test", null)));
    when(renapService.findCitizenByCui(CUI)).thenReturn(Optional.of(new Citizen(
        CUI, "Young", "Voter", LocalDate.of(2010, 1, 1), DEPARTMENT_CODE,
        MUNICIPALITY_CODE, true, null)));

    assertThrows(UserInvalidAgeException.class,
        () -> useCase.execute(new RegisterElectoralCommand(ELECTION_ID, USER_ID, REQUEST_DATE)));

    verify(repository, never()).existsByElectionIdAndUserId(ELECTION_ID, USER_ID);
  }

  @Test
  void rejectsWhenNoTableHasAvailableCapacity() {
    givenEligibleCitizen();
    when(electionService.findTablesByElectionIdAndMunicipalityCode(ELECTION_ID, MUNICIPALITY_CODE))
        .thenReturn(List.of());

    assertThrows(TablesNotFoundException.class,
        () -> useCase.execute(new RegisterElectoralCommand(ELECTION_ID, USER_ID, REQUEST_DATE)));
  }

  private void givenEligibleCitizen() {
    when(electionService.findElectionById(ELECTION_ID))
        .thenReturn(Optional.of(election(ElectionState.PROGRAMADA)));
    when(userLookUp.findById(USER_ID)).thenReturn(Optional.of(
        new UserModel(USER_ID, CUI, true, "voter@example.test", LocalDate.of(1980, 1, 1))));
    when(renapService.findCitizenByCui(CUI)).thenReturn(Optional.of(new Citizen(
        CUI, "Voter", "Citizen", LocalDate.of(1980, 1, 1), DEPARTMENT_CODE,
        MUNICIPALITY_CODE, true, null)));
    when(repository.existsByElectionIdAndUserId(ELECTION_ID, USER_ID)).thenReturn(false);
  }
}

package com.sa.elecciones.votaciones.feat.registerelectoral.application;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import org.springframework.stereotype.Service;

import com.sa.elecciones.elections.application.api.IElection;
import com.sa.elecciones.elections.application.model.ElectionData;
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
import com.sa.elecciones.votaciones.feat.registerelectoral.application.error.CitizenNotFoundForRegistrationException;
import com.sa.elecciones.votaciones.feat.registerelectoral.application.error.ElectionInvalidStateForRegistrationException;
import com.sa.elecciones.votaciones.feat.registerelectoral.application.error.ElectionNotFoundForRegistrationException;
import com.sa.elecciones.votaciones.feat.registerelectoral.application.error.TablesNotFoundException;
import com.sa.elecciones.votaciones.feat.registerelectoral.application.error.UserInvalidAgeException;
import com.sa.elecciones.votaciones.feat.registerelectoral.application.error.UserInvalidException;
import com.sa.elecciones.votaciones.feat.registerelectoral.application.error.UserNotFoundForRegistrationException;
import com.sa.elecciones.votaciones.feat.registerelectoral.application.port.out.IRegisterElectoralRepository;
import com.sa.elecciones.votaciones.feat.registerelectoral.application.port.out.IRegisterElectoralNotificationPort;

@Service
public class RegisterElectoralUseCase {
    private final IUserLookUp userLookUp;
    private final IRenap renapService;
    private final IElection electionService;
    private final IRegisterElectoralRepository repository;
    private final IRegisterElectoralNotificationPort notificationPort;
    private static final int MINIMUM_AGE = 18;
    private static final ZoneId ZONA = ZoneId.of("America/Guatemala");


    public RegisterElectoralUseCase(
            IUserLookUp userLookUp,
            IRenap renapService,
            IElection electionService,
            IRegisterElectoralRepository repository,
            IRegisterElectoralNotificationPort notificationPort) {
        this.userLookUp = userLookUp;
        this.renapService = renapService;
        this.electionService = electionService;
        this.repository = repository;
        this.notificationPort = notificationPort;
    }

    public RegisterElectoralResult execute(RegisterElectoralCommand command) {
        if (command == null || command.electionId() == null || command.userId() == null
                || command.registrationDate() == null) {
            throw new IllegalArgumentException("Los datos del registro electoral son obligatorios.");
        }

        ElectionData election = electionService.findElectionById(command.electionId())
                .orElseThrow(() -> new ElectionNotFoundForRegistrationException(command.electionId()));
        LocalDate deadline = election.voterRegistrationDeadline()
                .atZoneSameInstant(ZONA)
                .toLocalDate();
        if (election.state() != ElectionState.PROGRAMADA || deadline.isBefore(command.registrationDate())) {
            throw new ElectionInvalidStateForRegistrationException(command.electionId());
        }

        UserModel user = userLookUp.findById(command.userId())
                .orElseThrow(() -> new UserNotFoundForRegistrationException(command.userId()));
        if (!user.active()) {
            throw new UserInvalidException(command.userId());
        }

        Citizen citizen = renapService.findCitizenByCui(user.cui())
                .orElseThrow(() -> new CitizenNotFoundForRegistrationException(command.userId()));
        if (!citizen.enabled() || citizen.birthDate() == null) {
            throw new UserInvalidException(command.userId());
        }

        LocalDate electionDate = election.startDate().atZoneSameInstant(ZONA).toLocalDate();
        if (citizen.birthDate().plusYears(MINIMUM_AGE).isAfter(electionDate)) {
            throw new UserInvalidAgeException(command.userId());
        }

        if (repository.existsByElectionIdAndUserId(command.electionId(), command.userId())) {
            throw new AlreadyRegisteredForElectionException(command.electionId(), command.userId());
        }

        List<ElectoralTableData> tables = electionService.findTablesByElectionIdAndMunicipalityCode(
                command.electionId(), citizen.municipalityCode());
        if (tables.isEmpty()) {
            throw new TablesNotFoundException(command.electionId(), citizen.municipalityCode());
        }

        RegisterElectoralData savedRegistration = null;
        ElectoralTableData assignedTable = null;
        for (ElectoralTableData availableTable : tables) {
            RegisterElectoralData registrationToSave = new RegisterElectoralData(
                    null,
                    command.electionId(),
                    command.userId(),
                    availableTable.id(),
                    citizen.departmentCode(),
                    citizen.municipalityCode(),
                    true,
                    command.registrationDate().atStartOfDay(ZONA).toOffsetDateTime()
            );
            try {
                savedRegistration = repository.save(registrationToSave);
                assignedTable = availableTable;
                break;
            } catch (ElectoralTableCapacityUnavailableException exception) {
                // The table may have filled after the availability query; try the next candidate.
            }
        }
        if (savedRegistration == null || assignedTable == null) {
            throw new TablesNotFoundException(command.electionId(), citizen.municipalityCode());
        }

        notificationPort.publish(new ElectoralRegistrationCompletedData(
                savedRegistration.id(),
                savedRegistration.electionId(),
                savedRegistration.userId(),
                savedRegistration.municipalityCode(),
                assignedTable.stationCode(),
                assignedTable.code(),
                savedRegistration.registeredAt()
        ));

        return new RegisterElectoralResult(
                savedRegistration.id(),
                citizen.cui(),
                citizen.firstNames(),
                citizen.lastNames(),
                citizen.birthDate(),
                citizen.municipalityCode(),
                savedRegistration.registeredAt().atZoneSameInstant(ZONA).toLocalDate(),
                savedRegistration.electionId(),
                savedRegistration.electoralTableId(),
                assignedTable.pollingStationId()
        );
    }
}

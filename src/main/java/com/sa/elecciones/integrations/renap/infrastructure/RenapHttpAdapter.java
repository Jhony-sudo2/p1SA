package com.sa.elecciones.integrations.renap.infrastructure;

import org.springframework.stereotype.Component;

import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import com.sa.elecciones.integrations.renap.api.Citizen;
import com.sa.elecciones.integrations.renap.api.Department;
import com.sa.elecciones.integrations.renap.api.IntegrationException;
import com.sa.elecciones.integrations.renap.api.Municipality;
import com.sa.elecciones.integrations.renap.api.RenapPort;
import com.sa.elecciones.integrations.renap.infrastructure.client.RenapCitizenHttpClient;
import com.sa.elecciones.integrations.renap.infrastructure.client.RenapTerritoriesHttpClient;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Supplier;

@Component
public class RenapHttpAdapter implements RenapPort {

    private final RenapCitizenHttpClient citizenClient;
    private final RenapTerritoriesHttpClient territoriesClient;
    private final RenapMapper mapper;

    public RenapHttpAdapter(
            RenapCitizenHttpClient citizenClient,
            RenapTerritoriesHttpClient territoriesClient,
            RenapMapper mapper
    ) {

        this.citizenClient = citizenClient;
        this.territoriesClient = territoriesClient;
        this.mapper = mapper;
    }

    // ==========================================
    // CIUDADANOS
    // ==========================================

    @Override
    public Optional<Citizen> findCitizenByCui(
            String cui
    ) {

        return findOne(
                "consultar ciudadano",
                () -> citizenClient.findByCui(cui),
                mapper::toCitizen
        );
    }

    // ==========================================
    // DEPARTAMENTOS
    // ==========================================

    @Override
    public List<Department> findDepartments() {

        return findMany(
                "consultar departamentos",
                territoriesClient::findAllDepartments,
                mapper::toDepartment
        );
    }

    @Override
    public Optional<Department> findDepartmentByCode(
            String code
    ) {

        return findOne(
                "consultar departamento",
                () -> territoriesClient.findDepartmentByCode(code),
                mapper::toDepartment
        );
    }

    // ==========================================
    // MUNICIPIOS
    // ==========================================

    @Override
    public List<Municipality> findMunicipalities() {

        return findMany(
                "consultar municipios",
                territoriesClient::findAllMunicipalities,
                mapper::toMunicipality
        );
    }

    @Override
    public Optional<Municipality> findMunicipalityByCode(
            String code
    ) {

        return findOne(
                "consultar municipio",
                () -> territoriesClient.findMunicipalityByCode(code),
                mapper::toMunicipality
        );
    }

    // ==========================================
    // MÉTODOS AUXILIARES
    // ==========================================

    private <S, T> Optional<T> findOne(
            String operation,
            Supplier<S> request,
            Function<S, T> mapperFunction
    ) {

        try {

            return Optional.ofNullable(request.get())
                    .map(mapperFunction);

        } catch (HttpClientErrorException.NotFound exception) {

            // Un 404 significa que el recurso no existe.
            return Optional.empty();

        } catch (RestClientResponseException exception) {

            throw new IntegrationException(
                    "RENAP respondió con HTTP "
                            + exception.getStatusCode().value()
                            + " al " + operation,
                    exception
            );

        } catch (RestClientException exception) {

            throw new IntegrationException(
                    "No fue posible comunicarse con RENAP al "
                            + operation,
                    exception
            );
        }
    }

    private <S, T> List<T> findMany(
            String operation,
            Supplier<List<S>> request,
            Function<S, T> mapperFunction
    ) {

        try {

            List<S> responses = request.get();

            if (responses == null) {
                return List.of();
            }

            return responses.stream()
                    .map(mapperFunction)
                    .toList();

        } catch (RestClientResponseException exception) {

            throw new IntegrationException(
                    "RENAP respondió con HTTP "
                            + exception.getStatusCode().value()
                            + " al " + operation,
                    exception
            );

        } catch (RestClientException exception) {

            throw new IntegrationException(
                    "No fue posible comunicarse con RENAP al "
                            + operation,
                    exception
            );
        }
    }
}

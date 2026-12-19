package com.sa.elecciones.integrations.renap.infrastructure;

import org.springframework.stereotype.Component;

import com.sa.elecciones.integrations.renap.api.Citizen;
import com.sa.elecciones.integrations.renap.api.Department;
import com.sa.elecciones.integrations.renap.api.Municipality;
import com.sa.elecciones.integrations.renap.infrastructure.client.dto.CitizenResponse;
import com.sa.elecciones.integrations.renap.infrastructure.client.dto.DepartamentResponse;
import com.sa.elecciones.integrations.renap.infrastructure.client.dto.MunicipalityResponse;

@Component
public class RenapMapper {

    public Citizen toCitizen(
            CitizenResponse response
    ) {

        return new Citizen(
                response.cui(),
                response.firstNames(),
                response.lastNames(),
                response.birthDate(),
                response.departmentCode(),
                response.municipalityCode(),
                Boolean.TRUE.equals(response.enabled()),
                response.updatedAt()
        );
    }

    public Department toDepartment(
            DepartamentResponse response
    ) {

        return new Department(
                response.code(),
                response.name()
        );
    }

    public Municipality toMunicipality(
            MunicipalityResponse response
    ) {

        return new Municipality(
                response.code(),
                response.name(),
                response.departmentCode()
        );
    }
}
package com.sa.elecciones.integrations.renap.infrastructure.client;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;

import com.sa.elecciones.integrations.renap.infrastructure.client.dto.DepartamentResponse;
import com.sa.elecciones.integrations.renap.infrastructure.client.dto.MunicipalityResponse;

import org.springframework.http.MediaType;

import java.util.List;

@HttpExchange(accept = MediaType.APPLICATION_JSON_VALUE)
public interface RenapTerritoriesHttpClient {

    // Listado de departamentos.
    @GetExchange("/departments/")
    List<DepartamentResponse> findAllDepartments();

    // Consulta de un departamento.
    @GetExchange("/departments/{code}/")
    DepartamentResponse findDepartmentByCode(
            @PathVariable("code") String code
    );

    // Listado de municipios.
    @GetExchange("/municipalities/")
    List<MunicipalityResponse> findAllMunicipalities();

    // Consulta de un municipio.
    @GetExchange("/municipalities/{code}/")
    MunicipalityResponse findMunicipalityByCode(
            @PathVariable("code") String code
    );
}
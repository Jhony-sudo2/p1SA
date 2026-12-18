package com.sa.elecciones.integrations.renap.infrastructure.client;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;

import com.sa.elecciones.integrations.renap.infrastructure.client.dto.CitizenResponse;

import org.springframework.http.MediaType;

@HttpExchange(accept = MediaType.APPLICATION_JSON_VALUE)
public interface RenapCitizenHttpClient {

    @GetExchange("/citizens/{cui}/")
    CitizenResponse findByCui(
            @PathVariable("cui") String cui
    );
}
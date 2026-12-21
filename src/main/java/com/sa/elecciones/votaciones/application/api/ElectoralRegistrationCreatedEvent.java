package com.sa.elecciones.votaciones.application.api;

public record ElectoralRegistrationCreatedEvent(
    Long registrationId, Long electionId, Long electoralTableId) {}

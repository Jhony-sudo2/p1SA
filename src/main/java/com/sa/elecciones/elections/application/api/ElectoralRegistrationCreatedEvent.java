package com.sa.elecciones.elections.application.api;

public record ElectoralRegistrationCreatedEvent(
    Long registrationId, Long electionId, Long electoralTableId) {}

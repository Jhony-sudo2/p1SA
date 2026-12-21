package com.sa.elecciones.votaciones.infrastructure.notifications;

import com.sa.elecciones.votaciones.application.model.ElectoralRegistrationCompletedData;

public record ElectoralRegistrationCompletedEvent(ElectoralRegistrationCompletedData registration) {}

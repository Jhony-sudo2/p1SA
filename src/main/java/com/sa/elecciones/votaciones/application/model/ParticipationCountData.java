package com.sa.elecciones.votaciones.application.model;

public record ParticipationCountData(
    String departmentCode,
    String municipalityCode,
    long registeredVoters,
    long participants) {}

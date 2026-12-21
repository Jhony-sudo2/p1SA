package com.sa.elecciones.votaciones.feat.consultparticipation.application;

public record ConsultParticipationQuery(
    Long electionId,
    String departmentCode,
    String municipalityCode) {}

package com.sa.elecciones.votaciones.feat.consultparticipation.web;

public record ConsultParticipationRequest(
    Long electionId, String departmentCode, String municipalityCode) {}

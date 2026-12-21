package com.sa.elecciones.votaciones.feat.consultregistration.web;

import com.sa.elecciones.votaciones.feat.consultregistration.application.ConsultRegistrationQuery;
import com.sa.elecciones.votaciones.feat.consultregistration.application.ConsultRegistrationResult;

public final class Mapper {
  private Mapper() {}

  public static ConsultRegistrationQuery toQuery(ConsultRegistrationRequest request) {
    return new ConsultRegistrationQuery(request.electionId(), request.userId());
  }

  public static ConsultRegistrationResponse toResponse(ConsultRegistrationResult result) {
    return new ConsultRegistrationResponse(
        result.election().id(), result.election().code(), result.election().name(),
        result.registration().departmentCode(), result.registration().municipalityCode(),
        result.station().code(), result.station().name(), result.station().address(),
        result.table().code(), result.registration().registeredAt());
  }
}

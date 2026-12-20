package com.sa.elecciones.elections.features.managepollingstations.web;

import com.sa.elecciones.elections.application.model.PollingStationData;
import com.sa.elecciones.elections.features.managepollingstations.application.ManagePollingStationsResult;
import com.sa.elecciones.elections.features.managepollingstations.application.PollingStationCommand;
import java.util.List;

public final class Mapper {
  private Mapper() {}

  public static PollingStationCommand toCommand(String electionCode,
      ManagePollingStationsRequest request) {
    return new PollingStationCommand(electionCode, request.code(), request.name(), request.address(),
        request.departmentCode(), request.municipalityCode(), request.evaluationDate());
  }

  public static ManagePollingStationsResponse toResponse(ManagePollingStationsResult result) {
    return toResponse(result.station());
  }

  public static List<ManagePollingStationsResponse> toListResponse(ManagePollingStationsResult result) {
    return result.stations().stream().map(Mapper::toResponse).toList();
  }

  private static ManagePollingStationsResponse toResponse(PollingStationData data) {
    return new ManagePollingStationsResponse(data.id(), data.electionId(), data.electionCode(),
        data.code(), data.name(), data.address(), data.departmentCode(), data.municipalityCode(),
        data.createdAt(), data.updatedAt());
  }
}

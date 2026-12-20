package com.sa.elecciones.elections.features.managepollingstations.application;

import com.sa.elecciones.elections.application.model.PollingStationData;
import java.util.List;

public record ManagePollingStationsResult(List<PollingStationData> stations, PollingStationData station) {
  public static ManagePollingStationsResult forList(List<PollingStationData> stations) {
    return new ManagePollingStationsResult(stations, null);
  }

  public static ManagePollingStationsResult forStation(PollingStationData station) {
    return new ManagePollingStationsResult(List.of(), station);
  }
}

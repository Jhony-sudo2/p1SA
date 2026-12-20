package com.sa.elecciones.elections.features.trackparty.application;

import com.sa.elecciones.elections.application.model.PartyTrackingData;
import java.util.List;

public record TrackPartyResult(List<PartyTrackingData> parties) {}

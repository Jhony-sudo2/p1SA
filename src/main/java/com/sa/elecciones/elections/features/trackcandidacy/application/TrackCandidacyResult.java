package com.sa.elecciones.elections.features.trackcandidacy.application;

import com.sa.elecciones.elections.application.model.CandidacyTrackingData;
import java.util.List;

public record TrackCandidacyResult(List<CandidacyTrackingData> candidacies) {}

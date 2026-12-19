package com.sa.elecciones.territories.features.synchronize.scheduling;

import com.sa.elecciones.territories.features.synchronize.application.SynchronizeTerritoriesUseCase;
import com.sa.elecciones.territories.features.synchronize.application.TerritorySyncResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class TerritorySyncScheduler {
  private static final Logger LOGGER = LoggerFactory.getLogger(TerritorySyncScheduler.class);

  private final SynchronizeTerritoriesUseCase synchronizeTerritoriesUseCase;

  public TerritorySyncScheduler(SynchronizeTerritoriesUseCase synchronizeTerritoriesUseCase) {
    this.synchronizeTerritoriesUseCase = synchronizeTerritoriesUseCase;
  }

  @Scheduled(
      initialDelayString = "${territories.sync.initial-delay:PT0S}",
      fixedDelayString = "${territories.sync.delay:PT24H}")
  public void synchronize() {
    TerritorySyncResult result = synchronizeTerritoriesUseCase.execute();
    LOGGER.info(
        "RENAP territory catalog synchronized: {} departments, {} municipalities at {}",
        result.departmentCount(),
        result.municipalityCount(),
        result.synchronizedAt());
  }
}
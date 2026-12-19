package com.sa.elecciones.territories.infrastructure.config;

import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

@Configuration
@EnableScheduling
public class TerritorySchedulingConfiguration {
  @Bean
  public Clock territoryClock() {
    return Clock.systemUTC();
  }
}
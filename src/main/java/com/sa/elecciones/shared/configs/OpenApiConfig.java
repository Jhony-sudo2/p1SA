package com.sa.elecciones.shared.configs;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import java.util.List;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(info = @Info(
    title = "API del Sistema Electoral",
    version = "v1",
    description = "API para administrar elecciones, partidos, candidaturas y centros de votación."))
@SecurityScheme(name = "bearerAuth", type = SecuritySchemeType.HTTP,
    scheme = "bearer", bearerFormat = "JWT", description = "Token JWT de acceso")
public class OpenApiConfig {
  @Bean
  public OpenApiCustomizer optionalBearerForPublicElectionCatalog() {
    return openApi -> {
      if (openApi.getPaths() == null) {
        return;
      }
      PathItem catalogPath = openApi.getPaths().get("/v1/elections/{code}/catalog");
      if (catalogPath != null && catalogPath.getGet() != null) {
        catalogPath.getGet().setSecurity(List.of(
            new SecurityRequirement().addList("bearerAuth"), new SecurityRequirement()));
      }
    };
  }
}

package com.sa.elecciones.integrations.renap.infrastructure.config;
import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "integrations.renap")
public record RenapProperties(
        String baseUrl,
        Duration connectTimeout,
        Duration readTimeout
) {

    public RenapProperties {
        if (baseUrl == null || baseUrl.isBlank()) {
            throw new IllegalArgumentException(
                    "RENAP baseUrl es obligatorio"
            );
        }

        connectTimeout = connectTimeout != null
                ? connectTimeout
                : Duration.ofSeconds(3);

        readTimeout = readTimeout != null
                ? readTimeout
                : Duration.ofSeconds(8);
    }
}
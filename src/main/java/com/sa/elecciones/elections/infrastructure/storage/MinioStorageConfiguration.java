package com.sa.elecciones.elections.infrastructure.storage;

import io.minio.MinioClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConditionalOnProperty(prefix = "storage", name = "provider", havingValue = "minio", matchIfMissing = true)
public class MinioStorageConfiguration {
  @Bean
  public MinioClient minioClient(
      @Value("${storage.minio.endpoint:http://localhost:9000}") String endpoint,
      @Value("${storage.minio.access-key:}") String accessKey,
      @Value("${storage.minio.secret-key:}") String secretKey) {
    return MinioClient.builder()
        .endpoint(endpoint)
        .credentials(accessKey, secretKey)
        .build();
  }
}

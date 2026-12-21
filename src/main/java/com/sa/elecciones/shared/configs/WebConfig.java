package com.sa.elecciones.shared.configs;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.CacheControl;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;

import jakarta.annotation.PostConstruct;
import java.nio.file.Path;
import java.time.Duration;

@Configuration
public class WebConfig implements org.springframework.web.servlet.config.annotation.WebMvcConfigurer {
    @PostConstruct
    public void init() {
        System.out.println("WebConfig cargado");
    }

    @Autowired
    private HeaderAuthInterceptor interceptor;

    @Value("${storage.local.directory:./uploads}")
    private String storageDirectory;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(interceptor)
                .addPathPatterns("/api/v1/**", "/v1/**");
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        Path publicDirectory = Path.of(storageDirectory).toAbsolutePath().normalize().resolve("public");
        String resourceLocation = publicDirectory.toUri().toString();
        if (!resourceLocation.endsWith("/")) {
            resourceLocation = resourceLocation + "/";
        }
        registry.addResourceHandler("/files/**")
                .addResourceLocations(resourceLocation)
                .setCacheControl(CacheControl.maxAge(Duration.ofHours(1)).cachePublic());
    }
}

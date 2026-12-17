package com.sa.elecciones.shared.configs;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;

import jakarta.annotation.PostConstruct;

@Configuration
public class WebConfig implements org.springframework.web.servlet.config.annotation.WebMvcConfigurer {
    @PostConstruct
    public void init() {
        System.out.println("WebConfig cargado");
    }

    @Autowired
    private HeaderAuthInterceptor interceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(interceptor)
                .addPathPatterns("/api/v1/**", "/v1/**");
    }
}

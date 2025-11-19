package com.fleetmanager.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class CorsConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        // Applica le regole CORS a tutti gli endpoint /api/**
        registry.addMapping("/api/**")
                // Le origini consentite
                .allowedOrigins("http://localhost:4200", "http://127.0.0.1:4200")
                // I metodi HTTP consentiti
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                // Tutti gli header consentiti
                .allowedHeaders("*")
                // Consenti l'invio di cookie e credenziali (necessario per le sessioni se non usassi JWT)
                .allowCredentials(true);
    }
}
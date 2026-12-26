package com.qtesteintegra.usuario.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/** Libera so o site para enviar o cadastro pelo navegador. Em producao, use o dominio do site. */
@Configuration
public class CorsConfig implements WebMvcConfigurer {

    @Value("${cors.origens:http://127.0.0.1:5500,http://localhost:5500}")
    private String[] origens;

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/leads")
                .allowedOrigins(origens)
                .allowedMethods("POST", "OPTIONS")
                .allowedHeaders("Content-Type");
    }
}

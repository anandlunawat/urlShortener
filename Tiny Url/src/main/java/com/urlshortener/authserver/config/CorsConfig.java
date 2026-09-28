package com.urlshortener.authserver.config;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration(proxyBeanMethods =  false)
public class CorsConfig {
    
    @Bean
    CorsConfigurationSource corsConfigurationSource( @Value("${app.security.spa-origin}") String spaOrigin) {
        CorsConfiguration tokenEndpointConfiguration = new CorsConfiguration();

        tokenEndpointConfiguration.setAllowedOrigins(List.of(spaOrigin));
        tokenEndpointConfiguration.setAllowedMethods(List.of("POST","OPTIONS"));
        tokenEndpointConfiguration.setAllowedHeaders(List.of("Content-Type"));
        tokenEndpointConfiguration.setAllowCredentials(false);
        tokenEndpointConfiguration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/oauth2/token", tokenEndpointConfiguration);

        return source;

    }

}

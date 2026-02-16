package com.petadoption.gateway.config;

import com.petadoption.gateway.filter.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class GatewayConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        return builder.routes()
                // Security Service - Public endpoints (no auth required)
                .route("security-service", r -> r
                        .path("/auth/**")
                        .filters(f -> f.filter(jwtAuthenticationFilter))
                        .uri("lb://SECURITYSERVICE"))

                // Pet Service - Protected endpoints
                .route("pet-service", r -> r
                        .path("/pet-service/**")
                        .filters(f -> f
                                .filter(jwtAuthenticationFilter)
                                .stripPrefix(1))
                        .uri("lb://PETSERVICE"))

                // Adopter Service - Protected endpoints
                .route("adopter-service", r -> r
                        .path("/adopter-service/**")
                        .filters(f -> f
                                .filter(jwtAuthenticationFilter)
                                .stripPrefix(1))
                        .uri("lb://ADOPTERSERVICE"))

                // Adoption Service - Protected endpoints
                .route("adoption-service", r -> r
                        .path("/adoption-service/**")
                        .filters(f -> f
                                .filter(jwtAuthenticationFilter)
                                .stripPrefix(1))
                        .uri("lb://ADOPTIONSERVICE"))

                // Medical Service - Protected endpoints
                .route("medical-service", r -> r
                        .path("/medical-service/**")
                        .filters(f -> f
                                .filter(jwtAuthenticationFilter)
                                .stripPrefix(1))
                        .uri("lb://MEDICALSERVICE"))

                // Validation Service - Protected endpoints
                .route("validation-service", r -> r
                        .path("/validation-service/**")
                        .filters(f -> f
                                .filter(jwtAuthenticationFilter)
                                .stripPrefix(1))
                        .uri("lb://VALIDATION-SERVICE"))

                .build();
    }
}
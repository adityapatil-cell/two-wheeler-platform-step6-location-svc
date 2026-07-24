package com.twowheeler.location.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.annotation.method.configuration.EnableReactiveMethodSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.ReactiveJwtAuthenticationConverterAdapter;
import org.springframework.security.web.server.SecurityWebFilterChain;

import java.util.List;

/**
 * Reactive security config — this service is WebFlux, so it needs its own
 * security setup distinct from CommonSecurityConfig (which is MVC/servlet-based
 * and lives in the common module, used by Workshop/Platform/Towing/Marketplace).
 *
 * Public WebSocket path /ws/tracking/** is intentionally permitted here —
 * the WebSocket handshake itself can't carry a Bearer header easily from
 * mobile WebSocket clients, so driverId/towRequestId in the path act as the
 * identity check at the application layer (production hardening: pass a
 * short-lived token as a query param and validate it in the handler).
 */
@Configuration
@EnableWebFluxSecurity
@EnableReactiveMethodSecurity
public class LocationSecurityConfig {

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
        http
            .csrf(ServerHttpSecurity.CsrfSpec::disable)
            .authorizeExchange(exchanges -> exchanges
                .pathMatchers("/actuator/health", "/actuator/info").permitAll()
                .pathMatchers("/ws/tracking/**").permitAll()
                .anyExchange().authenticated()
            )
            .oauth2ResourceServer(oauth2 -> oauth2
                .jwt(jwt -> jwt.jwtAuthenticationConverter(reactiveJwtAuthenticationConverter()))
            );
        return http.build();
    }

    @Bean
    public ReactiveJwtAuthenticationConverterAdapter reactiveJwtAuthenticationConverter() {
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(jwt -> {
            String role = jwt.getClaimAsString("custom:role");
            if (role == null) return List.of();
            String authority = "ROLE_" + role.toUpperCase().replace("-", "_");
            return List.of(new org.springframework.security.core.authority
                .SimpleGrantedAuthority(authority));
        });
        return new ReactiveJwtAuthenticationConverterAdapter(converter);
    }
}

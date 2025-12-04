package com.liftore.apis.configuration;

import com.liftore.apis.exception.RDAccessDeniedException;
import com.liftore.apis.jwt.RDJwtAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;

import java.util.List;

@Configuration
public class RDSecurityConfig {
    private static final String[] USER_URLS = {
            "/api/v1/secure/**",
            "/api/v1/auth/secure/**"
    };
    private static final String[] ADMIN_URLS = {
            "/api/v1/admin/**"
    };

    private static final String[] SELLER_DASHBOARD_URLS = {
            "/api/v1/dashboard/sellers/**"
    };
    private static final String[] PARTNER_DASHBOARD_URLS = {
            "/api/v1/dashboard/publishers/**"
    };

    private static final String[] PUBLIC_URLS = {
            "/api/v1/auth/public/**",
            "/api/v1/public/**",
            "/swagger-resources/**",
            "/swagger-ui/**",
            "/v3/api-docs/**",
            "/images/**",
            "/files/**",
            "/api/v1/payment/**",
            "/favicon.ico",
            "/actuator/**"
    };

    private final RDJwtAuthenticationFilter jwtAuthFilter;
    private final AuthenticationProvider authenticationProvider;

    public RDSecurityConfig(RDJwtAuthenticationFilter jwtAuthFilter, AuthenticationProvider authenticationProvider) {
        this.jwtAuthFilter = jwtAuthFilter;
        this.authenticationProvider = authenticationProvider;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        return http
                .cors(cors -> cors.configurationSource(request -> {
                    CorsConfiguration configuration = new CorsConfiguration();
                    configuration.setAllowedOrigins(List.of("*"));
                    configuration.setAllowedMethods(List.of("*"));
                    configuration.setAllowedHeaders(List.of("*"));
                    return configuration;
                }))
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(
                        auth -> auth.requestMatchers(PUBLIC_URLS)
                                .permitAll()
                                .requestMatchers(ADMIN_URLS).hasRole("ADMIN")
                                .requestMatchers(USER_URLS).hasRole("USER")
                                .requestMatchers(SELLER_DASHBOARD_URLS).hasAnyRole("SELLER_USER","ADMIN")
                                .requestMatchers(PARTNER_DASHBOARD_URLS).hasAnyRole("PARTNER_USER","ADMIN")
                                .anyRequest().authenticated()
                )
                .exceptionHandling(exceptionHandling ->
                        exceptionHandling.accessDeniedHandler(new RDAccessDeniedException()) // Set custom handler
                )
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authenticationProvider(authenticationProvider)
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }
}
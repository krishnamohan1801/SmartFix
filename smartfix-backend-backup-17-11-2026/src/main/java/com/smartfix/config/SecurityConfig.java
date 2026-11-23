
package com.smartfix.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.smartfix.security.JwtAuthenticationFilter;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }
    
    @Bean
    public FilterRegistrationBean<JwtAuthenticationFilter> jwtFilterRegistration(
            JwtAuthenticationFilter filter) {

        FilterRegistrationBean<JwtAuthenticationFilter> registration =
                new FilterRegistrationBean<>(filter);

        registration.setEnabled(false);

        return registration;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))

            .csrf(csrf -> csrf.disable())

            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )

            .exceptionHandling(exception -> exception
                .authenticationEntryPoint(
                    new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)
                )
            )

            .authorizeHttpRequests(auth -> auth

                // Public APIs
                .requestMatchers("/api/auth/**").permitAll()
                .requestMatchers("/error").permitAll()

                // Department APIs: all authenticated roles
                .requestMatchers(HttpMethod.GET, "/api/departments")
                    .hasAnyRole("STUDENT", "STAFF", "ADMIN")

                // Student APIs
                .requestMatchers(HttpMethod.POST, "/api/complaints")
                    .hasRole("STUDENT")

                .requestMatchers(HttpMethod.GET, "/api/complaints/my-complaints")
                    .hasRole("STUDENT")

                .requestMatchers(HttpMethod.GET, "/api/complaints/my-status-counts")
                    .hasRole("STUDENT")

                .requestMatchers(HttpMethod.GET, "/api/complaints/public")
                    .hasRole("STUDENT")

                .requestMatchers(HttpMethod.POST, "/api/complaints/similar")
                    .hasRole("STUDENT")

                // Staff APIs
                .requestMatchers(HttpMethod.GET, "/api/assignments/assigned-to-me")
                    .hasRole("STAFF")

                .requestMatchers(HttpMethod.PATCH, "/api/complaints/*/status")
                    .hasRole("STAFF")

                // Admin APIs
                .requestMatchers("/api/admin/**")
                    .hasRole("ADMIN")
                    
                    .requestMatchers(HttpMethod.GET, "/api/complaints")
                    .hasRole("ADMIN")
                    
                    .requestMatchers(HttpMethod.PATCH, "/api/complaints/*/close")
                    .hasRole("ADMIN")
                    
                    .requestMatchers(HttpMethod.PATCH, "/api/complaints/*/reopen")
                    .hasRole("ADMIN")

                .requestMatchers(HttpMethod.POST, "/api/assignments")
                    .hasRole("ADMIN")

                .requestMatchers(HttpMethod.PATCH, "/api/complaints/*/priority")
                    .hasRole("ADMIN")

                // Other APIs require authentication
                .anyRequest().authenticated()
            )

            .addFilterBefore(
                jwtAuthenticationFilter,
                UsernamePasswordAuthenticationFilter.class
            );

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();

        configuration.setAllowedOrigins(List.of(
                "http://localhost:5500",
                "http://127.0.0.1:5500",
                "http://localhost:4173",
                "http://127.0.0.1:4173"
        ));
        configuration.setAllowedMethods(List.of(
                "GET",
                "POST",
                "PUT",
                "PATCH",
                "DELETE",
                "OPTIONS"
        ));
        configuration.setAllowedHeaders(List.of(
                "Authorization",
                "Content-Type",
                "Accept"
        ));
        configuration.setAllowCredentials(false);

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);

        return source;
    }
}

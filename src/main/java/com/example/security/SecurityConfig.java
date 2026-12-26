
package com.example.security;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

        private final JwtAuthenticationFilter jwtAuthenticationFilter;

        public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
                this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        }

        // Cors Config
        @Bean
        public CorsConfigurationSource corsConfigurationSource() {

                CorsConfiguration configuration = new CorsConfiguration();

                configuration.setAllowedOrigins(
                                List.of("http://localhost:5173"));

                configuration.setAllowedMethods(
                                List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));

                configuration.setAllowedHeaders(
                                List.of("Authorization", "Content-Type"));

                configuration.setAllowCredentials(true);

                UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();

                source.registerCorsConfiguration("/**", configuration);

                return source;
        }

        // JWT Filter
        @Bean
        public SecurityFilterChain securityFilterChain(HttpSecurity http)
                        throws Exception {

                http
                                .cors(Customizer.withDefaults())

                                .csrf(csrf -> csrf.disable())

                                .authorizeHttpRequests(auth -> auth

                                                .requestMatchers("/api/auth/**")
                                                .permitAll()

                                                .requestMatchers(HttpMethod.GET, "/api/videos")
                                                .permitAll()

                                                .requestMatchers(HttpMethod.GET, "/api/videos/**")
                                                .permitAll()

                                                .requestMatchers(HttpMethod.GET, "/api/comments/**")
                                                .permitAll()
                                                
                                                .requestMatchers(HttpMethod.GET, "/api/users/*/profile")
                                                .permitAll()

                                                .requestMatchers(HttpMethod.GET, "/api/admin/categories")
                                                .permitAll()

                                                .requestMatchers(HttpMethod.GET, "/api/admin/overview")
                                                .hasRole("ADMIN")

                                                .requestMatchers("/api/admin/users")
                                                .hasRole("ADMIN")

                                                .requestMatchers("/api/admin/users/**")
                                                .hasRole("ADMIN")

                                                .requestMatchers("/api/admin/videos")
                                                .hasRole("ADMIN")

                                                .requestMatchers("/api/admin/videos/**")
                                                .hasRole("ADMIN")

                                                .requestMatchers("/api/admin/categories")
                                                .hasRole("ADMIN")

                                                .requestMatchers("/api/admin/categories/**")
                                                .hasRole("ADMIN")

                                                .anyRequest().authenticated())
                                .sessionManagement(session -> session
                                                .sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                                .addFilterBefore(
                                                jwtAuthenticationFilter,
                                                UsernamePasswordAuthenticationFilter.class);

                return http.build();
        }
}

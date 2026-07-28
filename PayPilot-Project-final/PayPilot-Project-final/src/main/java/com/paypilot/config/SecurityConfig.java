/**
 * ============================================================================
 * Project       : PayPilot - Bill Management System
 * Module        : Authentication
 * Class         : SecurityConfig
 *
 * Description   :
 * This class contains the security configuration for the application.
 * It defines authentication rules, CORS settings, and password encryption.
 *
 * Author        : Siddharth
24 July 2026
 * Version       : 1.0
 * ============================================================================
 */

package com.paypilot.config;

import java.util.Arrays;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

/**
 * Configures application security settings.
 */
/**
 * Represents the SecurityConfig Java component.
 *
 * @author Siddharth
 */

@Configuration
public class SecurityConfig {

    /**
     * Configures Spring Security rules for the application.
     *
     * - Disables CSRF protection for REST APIs.
     * - Permits all API access without JWT authentication.
     * - Disables default login form and HTTP Basic authentication.
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        http
                /** Disable CSRF because the application uses REST APIs. */
                .csrf(csrf -> csrf.disable())

                /** Configure API access permissions. */
                .authorizeHttpRequests(auth -> auth
                        .anyRequest().permitAll()
                )

                /** Disable Spring Security default login page. */
                .formLogin(form -> form.disable())

                /** Disable HTTP Basic authentication. */
                .httpBasic(basic -> basic.disable());

        return http.build();
    }

    /**
     * Configures Cross-Origin Resource Sharing (CORS).
     * This allows the Angular frontend to communicate
     * with the Spring Boot backend.
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration config = new CorsConfiguration();

        /** Allow requests from Angular application. */
        config.setAllowedOrigins(Arrays.asList("http://localhost:4200"));

        /** Allow commonly used HTTP methods. */
        config.setAllowedMethods(Arrays.asList(
                "GET", "POST", "PUT", "DELETE", "OPTIONS"));

        /** Allow all request headers. */
        config.setAllowedHeaders(Arrays.asList("*"));

        /** Allow credentials such as authentication headers or cookies. */
        config.setAllowCredentials(true);

        /** Apply CORS configuration to all API endpoints. */
        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", config);

        return source;
    }

    /**
     * Creates the password encoder bean.
     * Argon2 is used to securely hash user passwords
     * before storing them in the database.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {

        /** Length of randomly generated salt. */
        int saltLength = 16;

        /** Length of the generated password hash. */
        int hashLength = 32;

        /** Number of threads used during hashing. */
        int parallelism = 1;

        /** Memory used for hashing (64 MB). */
        int memoryKb = 65536;

        /** Number of hashing iterations. */
        int iterations = 3;

        return new Argon2PasswordEncoder(
                saltLength,
                hashLength,
                parallelism,
                memoryKb,
                iterations
        );
    }
}

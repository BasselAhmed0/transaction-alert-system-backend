package com.bensystems.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * TODO guidance for Spring Security configuration.
 *
 * Suggested minimal responsibilities:
 * - Define a `SecurityFilterChain` bean that:
 * - Disables CSRF for stateless APIs (or configures it appropriately)
 * - Sets session management to `SessionCreationPolicy.STATELESS`
 * - Permits anonymous access to `/api/auth/**`, `/actuator/**`, and dev
 * endpoints
 * - Secures all other endpoints
 * - Adds the JWT authentication filter before
 * `UsernamePasswordAuthenticationFilter`
 * - Provide a `PasswordEncoder` bean (use BCrypt with a sensible strength, e.g.
 * 12)
 * - Expose an `AuthenticationManager` via `AuthenticationConfiguration`
 * - Configure CORS to allow frontend origins (e.g., http://localhost:4200) if
 * needed
 *
 * Implementation notes:
 * - Enable method security (`@EnableMethodSecurity`) when adding role-based
 * checks
 * - Keep dev-only settings (H2 console frame options) guarded by profiles
 * - Add unit/integration tests to verify protected endpoints return 401 without
 * a token
 */
@Configuration
public class SecurityConfig {

    // TODO: implement the SecurityFilterChain, PasswordEncoder, and
    // AuthenticationManager beans.
    private final JwtAuthenticationFilter jwtAuthFilter;
    private final CustomUserDetailsService customUserDetailsService;
    private final PasswordEncoder passwordEncoder;

    public SecurityConfig(
            CustomUserDetailsService customUserDetailsService,
            JwtAuthenticationFilter jwtAuthFilter,
            PasswordEncoder passwordEncoder) {
        this.customUserDetailsService = customUserDetailsService;
        this.jwtAuthFilter = jwtAuthFilter;
        this.passwordEncoder = passwordEncoder;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity) throws Exception {
        return httpSecurity.csrf(csrf -> csrf.disable())
                .sessionManagement(sess -> sess.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // Public endpoints
                        .requestMatchers("/api/auth/**", "/actuator/**").permitAll()

                        // Everything else secured
                        .anyRequest().authenticated())
                .authenticationProvider(authenticationProvider())
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class).build();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(customUserDetailsService);
        provider.setPasswordEncoder(passwordEncoder);
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

}

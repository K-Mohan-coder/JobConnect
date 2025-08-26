package com.jobconnect.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity // Enables method-level security (e.g., @PreAuthorize)
public class WebSecurityConfig {

    @Autowired
    private CustomUserDetailsService userDetailsService;

    /**
     * Password encoder bean using BCrypt.
     * Ensures secure hashing of passwords.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * DaoAuthenticationProvider connects UserDetailsService with password encoder.
     * Handles authentication logic.
     */
    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    /**
     * Exposes AuthenticationManager bean for use in other services if needed.
     */
    @Bean
    public AuthenticationManager authenticationManager(
            org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration config)
            throws Exception {
        return config.getAuthenticationManager();
    }

    /**
     * Configure the security filter chain with URL protections,
     * custom login & logout handling, session management, and error handling.
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // Cross-Site Request Forgery protection enabled in production.
            // Disabled here for development; remove this line before production.
            .csrf(csrf -> csrf.disable())

            // Session management configuration.
            // By default, using STATELESS or IF_REQUIRED depending on deployment needs.
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
            )

            // Authorize web requests to various resources and endpoints.
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(
                    "/register**",
                    "/login**",
                    "/css/**",
                    "/js/**",
                    "/images/**",
                    "/webjars/**",
                    "/favicon.ico"
                ).permitAll() // Static and auth pages available publicly.

                // Restrict access by role for application-specific URLs
                .requestMatchers("/employer/**").hasRole("EMPLOYER")
                .requestMatchers("/seeker/**").hasRole("JOB_SEEKER")

                // All other requests require authentication
                .anyRequest().authenticated()
            )

            // Login form configuration.
            .formLogin(form -> form
                .loginPage("/login")          // Custom login page URL
                .defaultSuccessUrl("/", true) // Redirect after login handled by HomeController
                .failureUrl("/login?error")   // URL on auth failure
                .permitAll()
            )

            // Logout configuration.
            .logout(logout -> logout
                // Matches GET & POST /logout for compatibility.
                .logoutRequestMatcher(new AntPathRequestMatcher("/logout"))
                .logoutSuccessUrl("/login?logout")
                .invalidateHttpSession(true)  // Clear session on logout
                .deleteCookies("JSESSIONID")  // Clear session cookies
                .permitAll()
            )

            // Exception handling configuration.
            .exceptionHandling(ex -> ex
                .accessDeniedPage("/access-denied") // Custom access denied page
            )

            // Headers & security best practices (can be customized/enhanced)
            .headers(headers -> headers
                .cacheControl(cache -> cache.disable()) // Example: disable caching
            );

        return http.build();
    }
}

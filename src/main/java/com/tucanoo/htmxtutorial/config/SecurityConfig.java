package com.tucanoo.htmxtutorial.config;

import io.github.wimdeblauwe.htmx.spring.boot.security.HxRefreshHeaderAuthenticationEntryPoint;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.util.matcher.RequestHeaderRequestMatcher;

/**
 * Spring Security configuration demonstrating HTMX integration patterns.
 *
 * KEY CONCEPTS FROM THE ARTICLE:
 *
 * 1. CSRF Protection — CSRF is enabled by default. When you use the hx: Thymeleaf
 *    dialect (e.g. hx:post instead of hx-post), the CSRF token is automatically
 *    injected into request headers. No manual setup needed.
 *
 * 2. HxRefreshHeaderAuthenticationEntryPoint — When a user's session expires mid-
 *    interaction, normal Spring Security would redirect to the login page. HTMX would
 *    then swap that login HTML into whatever small hx-target the user clicked (e.g. a
 *    table cell). The HxRefreshHeaderAuthenticationEntryPoint sends an HX-Refresh header
 *    instead, telling HTMX to do a full page reload so the login page displays correctly.
 *
 * 3. RequestHeaderRequestMatcher("HX-Request") — This matcher ensures the custom entry
 *    point only applies to HTMX requests. Regular browser navigation still gets the
 *    standard redirect to the login page.
 */
@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        // Custom entry point: sends HX-Refresh header for expired HTMX sessions
        var htmxEntryPoint = new HxRefreshHeaderAuthenticationEntryPoint();

        // Only apply to requests that include the HX-Request header (i.e. HTMX requests)
        var htmxRequestMatcher = new RequestHeaderRequestMatcher("HX-Request");

        http
            .authorizeHttpRequests(auth -> auth
                // Allow access to static resources, login page, and H2 console
                .requestMatchers("/login", "/css/**", "/js/**", "/h2-console/**").permitAll()
                // Everything else requires authentication
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .defaultSuccessUrl("/contacts", true)
                .permitAll()
            )
            .logout(logout -> logout
                .logoutSuccessUrl("/login?logout")
                .permitAll()
            )
            .exceptionHandling(ex -> ex
                // Use HX-Refresh for HTMX requests so the login page isn't
                // swapped into a random hx-target element
                .defaultAuthenticationEntryPointFor(htmxEntryPoint, htmxRequestMatcher)
            )
            // Allow H2 console to work (frames + CSRF)
            .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()))
            .csrf(csrf -> csrf.ignoringRequestMatchers("/h2-console/**"));

        return http.build();
    }

    /**
     * In-memory user for the tutorial. In production, use a database-backed
     * UserDetailsService or an OAuth2/OIDC provider.
     *
     * Login credentials: user / password
     */
    @Bean
    public UserDetailsService userDetailsService() {
        var user = User.withDefaultPasswordEncoder()
                .username("user")
                .password("password")
                .roles("USER")
                .build();
        return new InMemoryUserDetailsManager(user);
    }
}

package com.placement.dsa.security;

import com.placement.dsa.entity.User;
import com.placement.dsa.repository.UserRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final UserRepository userRepository;

    public SecurityConfig(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .headers(headers -> headers.frameOptions(HeadersConfigurer.FrameOptionsConfig::sameOrigin)) // For H2 console
            .authorizeHttpRequests(auth -> auth
                // Strictly Public endpoints
                .requestMatchers(
                    "/", "/about", "/features", "/how-it-works", "/companies", "/companies/**",
                    "/login", "/register", 
                    "/verify-email", "/resend-verification-otp",
                    "/forgot-password", "/verify-reset-code", "/reset-password",
                    "/css/**", "/js/**", "/img/**", "/images/**", "/icons/**", 
                    "/h2-console/**",
                    "/privacy-policy", "/terms", "/help", "/faq"
                ).permitAll()
                // Admin-only endpoints
                .requestMatchers("/admin/**").hasRole("ADMIN")
                // All other endpoints require authentication
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .successHandler((request, response, authentication) -> {
                    boolean isAdmin = authentication.getAuthorities().stream()
                            .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
                    if (isAdmin) {
                        response.sendRedirect("/admin/dashboard");
                    } else {
                        response.sendRedirect("/dashboard");
                    }
                })
                .failureHandler((request, response, exception) -> {
                    String username = request.getParameter("username");
                    String encoded = username != null ? URLEncoder.encode(username, StandardCharsets.UTF_8) : "";
                    boolean isDisabled = exception instanceof DisabledException
                            || (exception.getCause() instanceof DisabledException);
                    if (isDisabled) {
                        String identifier = username != null ? username.trim() : "";
                        boolean alreadyVerified = userRepository.findByUsername(identifier)
                                .or(() -> userRepository.findByUsernameIgnoreCase(identifier))
                                .or(() -> userRepository.findByEmailIgnoreCase(identifier))
                                .map(User::isEmailVerified)
                                .orElse(false);
                        if (alreadyVerified) {
                            response.sendRedirect("/login?disabled=true");
                        } else {
                            response.sendRedirect("/login?unverified=true&email=" + encoded);
                        }
                    } else {
                        response.sendRedirect("/login?error=true");
                    }
                })
                .permitAll()
            )
            .logout(logout -> logout
                .logoutRequestMatcher(new AntPathRequestMatcher("/logout"))
                .logoutSuccessUrl("/login?logout=true")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
            );

        return http.build();
    }
}

package com.petadoption.frontend.config;

import com.petadoption.frontend.service.SessionUserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf
                        // Disable CSRF for simplicity in this frontend - the backend handles its own security
                        // In production you'd keep CSRF enabled
                        .ignoringRequestMatchers("/auth/**")
                )
                .authorizeHttpRequests(auth -> auth
                        // Public pages - no login needed
                        .requestMatchers("/auth/login", "/auth/register", "/css/**", "/js/**", "/images/**", "/error").permitAll()
                        // Everything else requires our custom session check (handled by interceptor)
                        .anyRequest().permitAll()
                )
                .formLogin(form -> form.disable())  // We handle login ourselves
                .httpBasic(basic -> basic.disable())
                .logout(logout -> logout
                        .logoutUrl("/auth/logout")
                        .logoutSuccessUrl("/auth/login?logout")
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID")
                );

        return http.build();
    }
}
package fr.pd2s.backend.config;

import fr.pd2s.backend.security.JwtFilter;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.internal.annotation.SuppressFBWarnings;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@RequiredArgsConstructor
@SuppressFBWarnings("EI_EXPOSE_REP2")
public class SecurityConfig {
  private final JwtFilter jwtFilter;

  private static final String[] AUTH_WHITELIST = {
    "/api/auth/**", "/api/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html"
  };

  private static final String[] ADMIN_WHITELIST = {ApiEndpoints.REGISTER};

  @Bean
  public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

    http.csrf(csrf -> csrf.disable())
        .sessionManagement(
            session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .exceptionHandling(
            exceptions ->
                exceptions.authenticationEntryPoint(
                    new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
        .authorizeHttpRequests(
            auth ->
                auth.requestMatchers(AUTH_WHITELIST)
                    .permitAll()
                    .requestMatchers(ADMIN_WHITELIST)
                    .hasRole("ADMIN")
                    .requestMatchers("/api/**")
                    .hasAnyRole("USER", "ADMIN")
                    .anyRequest()
                    .permitAll())
        .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

    return http.build();
  }
}

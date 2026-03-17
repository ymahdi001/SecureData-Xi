package fr.univ.pd2s.backend.config;

import fr.univ.pd2s.backend.security.JwtFilter;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.internal.annotation.SuppressFBWarnings;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@RequiredArgsConstructor
@SuppressFBWarnings("EI_EXPOSE_REP2")
public class SecurityConfig {
  private final JwtFilter jwtFilter;

  @Bean
  public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
    final String LOGIN_PATH = ApiEndoints.API_BASE + ApiEndoints.LOGIN;
    final String FETCH_PATH = ApiEndoints.API_BASE + ApiEndoints.FETCH;
    final String REGISTER_PATH = ApiEndoints.API_BASE + ApiEndoints.REGISTER;

    http.csrf(csrf -> csrf.disable())
        .authorizeHttpRequests(
            auth ->
                auth.requestMatchers(LOGIN_PATH, FETCH_PATH)
                    .permitAll()
                    .requestMatchers(REGISTER_PATH)
                    .hasRole("ADMIN")
                    .anyRequest()
                    .authenticated())
        .httpBasic(Customizer.withDefaults())
        .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
        .httpBasic(Customizer.withDefaults());
    ;

    return http.build();
  }
}

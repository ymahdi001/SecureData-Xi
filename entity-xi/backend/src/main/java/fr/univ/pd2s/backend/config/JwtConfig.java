package fr.univ.pd2s.backend.config;

import fr.univ.pd2s.common_auth.service.JwtService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class JwtConfig {

  @Value("${application.security.jwt.secret-key}")
  private String secretKey;

  @Value("${application.security.jwt.expiration}")
  private long expirationMillis;

  @Bean
  public JwtService jwtService() {
    return new JwtService(secretKey, expirationMillis);
  }
}

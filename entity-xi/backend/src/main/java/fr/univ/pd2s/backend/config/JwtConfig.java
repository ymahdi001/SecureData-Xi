package fr.univ.pd2s.backend.config;

import fr.univ.pd2s.backend.exception.ConfigurationException;
import fr.univ.pd2s.common_auth.service.JwtService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class JwtConfig {

  @Value("${application.security.jwt.secret-key:}")
  private String secretKey;

  @Value("${application.security.jwt.expiration:}")
  private long expirationMillis;

  @Bean
  public JwtService jwtService() {
    if (secretKey == null || secretKey.isBlank()) {
      throw new ConfigurationException("JWT secret key is not configured!");
    }
    if (secretKey.length() < 32) { // 256 bits = 32 bytes minimum
      throw new ConfigurationException(
          "JWT secret key is too short. Must be at least 32 characters.");
    }
    if (expirationMillis <= 0) {
      throw new ConfigurationException("JWT expiration must be greater than 0");
    }
    return new JwtService(secretKey, expirationMillis);
  }
}

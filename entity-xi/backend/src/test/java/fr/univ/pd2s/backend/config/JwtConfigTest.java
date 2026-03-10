package fr.univ.pd2s.backend.config;

import static org.junit.jupiter.api.Assertions.*;

import fr.univ.pd2s.backend.exception.ConfigurationException;
import fr.univ.pd2s.common_auth.service.JwtService;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Encoders;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

class JwtConfigTest {

  private static final String SHORT_SECRET = "shortkey";
  private static final String BLANK_SECRET = "   ";
  private static final long VALID_EXPIRATION = 3600000L; // 1 heure
  private static final long INVALID_EXPIRATION = 0L;

  private static final String ERR_SECRET_NOT_CONFIGURED = "JWT secret key is not configured!";
  private static final String ERR_SECRET_TOO_SHORT =
      "JWT secret key is too short. Must be at least 32 characters.";
  private static final String ERR_EXPIRATION_INVALID = "JWT expiration must be greater than 0";
  // Generate a secure JWT secret key dynamically (minimum 256 bits)
  private static final String VALID_SECRET = generateValidSecret();

  private static String generateValidSecret() {
    var key = Keys.secretKeyFor(SignatureAlgorithm.HS256); // generate 256-bit secret
    return Encoders.BASE64.encode(key.getEncoded());
  }

  @Test
  void shouldCreateJwtServiceBean_whenValidSecretAndExpiration() {
    JwtConfig config = new JwtConfig();

    ReflectionTestUtils.setField(config, "secretKey", VALID_SECRET);
    ReflectionTestUtils.setField(config, "expirationMillis", VALID_EXPIRATION);

    JwtService jwtService = config.jwtService();

    assertNotNull(jwtService, "JwtService should be created");
  }

  @Test
  void shouldThrow_whenSecretIsNull() {
    JwtConfig config = new JwtConfig();

    ReflectionTestUtils.setField(config, "secretKey", null);
    ReflectionTestUtils.setField(config, "expirationMillis", VALID_EXPIRATION);

    ConfigurationException ex = assertThrows(ConfigurationException.class, config::jwtService);
    assertEquals(ERR_SECRET_NOT_CONFIGURED, ex.getMessage());
  }

  @Test
  void shouldThrow_whenSecretIsBlank() {
    JwtConfig config = new JwtConfig();

    ReflectionTestUtils.setField(config, "secretKey", BLANK_SECRET);
    ReflectionTestUtils.setField(config, "expirationMillis", VALID_EXPIRATION);

    ConfigurationException ex = assertThrows(ConfigurationException.class, config::jwtService);
    assertEquals(ERR_SECRET_NOT_CONFIGURED, ex.getMessage());
  }

  @Test
  void shouldThrow_whenSecretTooShort() {
    JwtConfig config = new JwtConfig();

    ReflectionTestUtils.setField(config, "secretKey", SHORT_SECRET);
    ReflectionTestUtils.setField(config, "expirationMillis", VALID_EXPIRATION);

    ConfigurationException ex = assertThrows(ConfigurationException.class, config::jwtService);
    assertEquals(ERR_SECRET_TOO_SHORT, ex.getMessage());
  }

  @Test
  void shouldThrow_whenExpirationInvalid() {
    JwtConfig config = new JwtConfig();

    ReflectionTestUtils.setField(config, "secretKey", VALID_SECRET);
    ReflectionTestUtils.setField(config, "expirationMillis", INVALID_EXPIRATION);

    ConfigurationException ex = assertThrows(ConfigurationException.class, config::jwtService);
    assertEquals(ERR_EXPIRATION_INVALID, ex.getMessage());
  }

  @Test
  void shouldThrow_whenExpirationNegative() {
    JwtConfig config = new JwtConfig();

    ReflectionTestUtils.setField(config, "secretKey", VALID_SECRET);
    ReflectionTestUtils.setField(config, "expirationMillis", -10L);

    ConfigurationException ex = assertThrows(ConfigurationException.class, config::jwtService);
    assertEquals(ERR_EXPIRATION_INVALID, ex.getMessage());
  }

  @Test
  void shouldCreateJwtService_whenSecretIsValid256bit() {
    JwtConfig config = new JwtConfig();

    ReflectionTestUtils.setField(config, "secretKey", generateValidSecret());
    ReflectionTestUtils.setField(config, "expirationMillis", VALID_EXPIRATION);

    JwtService jwtService = config.jwtService();

    assertNotNull(jwtService);
  }
}

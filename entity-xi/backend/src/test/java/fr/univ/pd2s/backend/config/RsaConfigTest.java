package fr.univ.pd2s.backend.config;

import static org.junit.jupiter.api.Assertions.*;

import fr.univ.pd2s.backend.exception.ConfigurationException;
import java.security.PublicKey;
import java.util.Base64;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

class RsaConfigTest {

  @Test
  void shouldCreateRsaPublicKeyWhenKeyIsValid() throws Exception {

    // Generate a small RSA key pair for the test
    var keyPairGenerator = java.security.KeyPairGenerator.getInstance("RSA");
    keyPairGenerator.initialize(2048);
    var keyPair = keyPairGenerator.generateKeyPair();

    String base64PublicKey = Base64.getEncoder().encodeToString(keyPair.getPublic().getEncoded());

    RsaConfig config = new RsaConfig();

    // Inject the Base64 key into the configuration class
    ReflectionTestUtils.setField(config, "PUBLIC_KEY_BASE64", base64PublicKey);

    // Execute the bean method
    PublicKey publicKey = config.rsaPublicKey();

    // Verify the result
    assertNotNull(publicKey);
    assertEquals("RSA", publicKey.getAlgorithm());
  }

  @Test
  void shouldThrowExceptionWhenKeyIsInvalid() {

    RsaConfig config = new RsaConfig();

    // Invalid Base64 key
    ReflectionTestUtils.setField(config, "PUBLIC_KEY_BASE64", "invalid-key");

    // Expect an exception during decoding or key generation
    assertThrows(Exception.class, config::rsaPublicKey);
  }

  @Test
  void shouldThrowConfigurationExceptionWhenKeyIsEmpty() {
    RsaConfig config = new RsaConfig();

    // Inject empty key
    ReflectionTestUtils.setField(config, "PUBLIC_KEY_BASE64", "");

    // Expect ConfigurationException if the key is blank
    assertThrows(
        ConfigurationException.class,
        config::rsaPublicKey,
        "Empty key should throw ConfigurationException");
  }

  @Test
  void shouldThrowConfigurationExceptionWhenKeyIsNull() {
    RsaConfig config = new RsaConfig();

    // Inject null key
    ReflectionTestUtils.setField(config, "PUBLIC_KEY_BASE64", null);

    ConfigurationException ex = assertThrows(ConfigurationException.class, config::rsaPublicKey);
    assertEquals("RSA public key is not configured!", ex.getMessage());
  }
}

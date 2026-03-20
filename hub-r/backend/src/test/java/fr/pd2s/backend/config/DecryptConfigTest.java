package fr.pd2s.backend.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import fr.pd2s.backend.exception.ConfigurationException;
import java.security.PrivateKey;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.util.ReflectionTestUtils;

@SpringBootTest(classes = DecryptConfig.class)
@ActiveProfiles("test")
class DecryptConfigTest {

  @Autowired private PrivateKey privateKey;

  @Test
  void privateKeyShouldBeLoaded() {
    assertNotNull(privateKey);
    assertEquals("RSA", privateKey.getAlgorithm());
  }

  @Test
  void shouldThrowExceptionWhenKeyIsMalformed() {
    DecryptConfig config = new DecryptConfig();
    ReflectionTestUtils.setField(config, "privateKeyBase64", "not a valid key");
    assertNotNull(
        assertThrows(
            IllegalArgumentException.class,
            () -> {
              config.privateKey();
            }));
  }

  @Test
  void shouldThrowExceptionWhenKeyIsNull() {
    DecryptConfig config = new DecryptConfig();
    ReflectionTestUtils.setField(config, "privateKeyBase64", null);
    assertNotNull(
        assertThrows(
            ConfigurationException.class,
            () -> {
              config.privateKey();
            }));
  }
}

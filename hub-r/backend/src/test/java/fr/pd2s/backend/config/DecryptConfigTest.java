package fr.pd2s.backend.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.security.PrivateKey;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class DecryptConfigTest {

  @Autowired private PrivateKey privateKey;

  @Test
  void privateKeyShouldBeLoaded() {
    assertNotNull(privateKey);
    assertEquals("RSA", privateKey.getAlgorithm());
  }
}

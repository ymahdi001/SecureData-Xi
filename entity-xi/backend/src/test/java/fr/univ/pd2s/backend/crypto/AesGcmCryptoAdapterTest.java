package fr.univ.pd2s.backend.crypto;

import static org.junit.jupiter.api.Assertions.*;

import fr.univ.pd2s.backend.model.EncryptionResult;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.util.Base64;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class AesGcmCryptoAdapterTest {
  private AesGcmCryptoAdapter aesService;
  private RsaCryptoAdapter rsaAdapter;

  @BeforeEach
  void setUp() throws Exception {
    // Generate a temporary RSA pair for testing
    KeyPairGenerator kpg = KeyPairGenerator.getInstance("RSA");
    kpg.initialize(2048);
    KeyPair keyPair = kpg.generateKeyPair();

    rsaAdapter = new RsaCryptoAdapter(keyPair.getPublic());
    aesService = new AesGcmCryptoAdapter(rsaAdapter);
  }

  @Test
  void testGenerateKey() {
    SymmetricKey key = aesService.generateKey();
    assertNotNull(key);
    assertEquals(32, key.getBytes().length); // AES-256 = 32 bytes
    assertNotNull(key.getSecretKey());
  }

  @Test
  void testEncryptPayload() {
    SymmetricKey key = aesService.generateKey();
    String payload = "{\"message\":\"Hello World\"}";

    EncryptionResult result = aesService.encrypt(payload, key);

    assertNotNull(result);
    assertNotNull(result.encryptedPayload());
    assertNotNull(result.encryptedKs());
    assertNotNull(result.iv());

    // Verify that IV is 12 bytes after decoding.
    assertEquals(12, Base64.getDecoder().decode(result.iv()).length);
  }
}

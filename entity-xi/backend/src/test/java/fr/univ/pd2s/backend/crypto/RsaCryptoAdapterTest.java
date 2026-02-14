package fr.univ.pd2s.backend.crypto;

import static org.junit.jupiter.api.Assertions.*;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.util.Base64;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class RsaCryptoAdapterTest {
  private RsaCryptoAdapter rsaAdapter;
  private SymmetricKey testKey;

  @BeforeEach
  void setUp() throws Exception {
    KeyPairGenerator kpg = KeyPairGenerator.getInstance("RSA");
    kpg.initialize(2048);
    KeyPair keyPair = kpg.generateKeyPair();

    rsaAdapter = new RsaCryptoAdapter(keyPair.getPublic());

    KeyGenerator kg = KeyGenerator.getInstance("AES");
    kg.init(256);
    SecretKey aesKey = kg.generateKey();
    testKey = new AesKeyAdapter(aesKey);
  }

  @Test
  void testEncryptKey() {
    String encryptedKey = rsaAdapter.encryptKey(testKey);
    assertNotNull(encryptedKey);
    assertTrue(encryptedKey.length() > 0);

    // Verify that the string is a valid Base64 string
    byte[] decoded = Base64.getDecoder().decode(encryptedKey);
    assertNotNull(decoded);
    assertTrue(decoded.length > 0);
  }
}

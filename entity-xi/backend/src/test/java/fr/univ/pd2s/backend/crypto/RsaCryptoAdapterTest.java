package fr.univ.pd2s.backend.crypto;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.univ.pd2s.backend.exception.CryptoException;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class RsaCryptoAdapterTest {
  private RsaCryptoAdapter rsaAdapter;
  private SymmetricKey testKey;

  // For decryption verification
  private PrivateKey rsaPrivateKey;

  private static final String TRANSFORMATION = "RSA/ECB/OAEPWithSHA-256AndMGF1Padding";

  @BeforeEach
  void setUp() throws Exception {
    KeyPairGenerator kpg = KeyPairGenerator.getInstance("RSA");
    kpg.initialize(2048);
    KeyPair keyPair = kpg.generateKeyPair();

    rsaAdapter = new RsaCryptoAdapter(keyPair.getPublic());
    rsaPrivateKey = keyPair.getPrivate();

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

  @Test
  void testEncryptKey_ShouldProduceDifferentEncryptedKeys_ForSameKey() {
    String encryptedKey1 = rsaAdapter.encryptKey(testKey);
    String encryptedKey2 = rsaAdapter.encryptKey(testKey);

    assertNotEquals(encryptedKey1, encryptedKey2);
  }

  @Test
  void testEncryptKey_ShouldProduceDifferentEncryptedKeys_ForDifferentKeys() throws Exception {
    KeyGenerator kg = KeyGenerator.getInstance("AES");
    kg.init(256);
    SecretKey aesKey = kg.generateKey();
    SymmetricKey testKey2 = new AesKeyAdapter(aesKey);

    String encryptedKey1 = rsaAdapter.encryptKey(testKey);
    String encryptedKey2 = rsaAdapter.encryptKey(testKey2);

    assertNotEquals(encryptedKey1, encryptedKey2);
  }

  @Test
  void testEncryptKey_ShouldThrowCryptoException_OnInvalidKey() {
    RsaCryptoAdapter invalidAdapter = new RsaCryptoAdapter(null);
    assertThrows(CryptoException.class, () -> invalidAdapter.encryptKey(testKey));
  }

  @Test
  void testEncryptKey_ShouldProduceDecryptableData() throws Exception {
    String encryptedKey = rsaAdapter.encryptKey(testKey);
    byte[] testKeyBytes = testKey.getBytes();

    // Decrypt the key using the private key to verify correctness
    Cipher cipher = Cipher.getInstance(TRANSFORMATION);
    cipher.init(Cipher.DECRYPT_MODE, rsaPrivateKey);
    byte[] decryptedBytes = cipher.doFinal(Base64.getDecoder().decode(encryptedKey));

    assertNotNull(decryptedBytes);
    assertArrayEquals(testKeyBytes, decryptedBytes);
  }
}

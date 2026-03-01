package fr.pd2s.backend.decryption;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.util.Base64;
import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import org.junit.jupiter.api.Test;

class RsaPrivateKeyAdapterTest {

  @Test
  void shouldDecryptRsaKey() throws Exception {
    KeyPairGenerator keyPairGen = KeyPairGenerator.getInstance("RSA");
    keyPairGen.initialize(2048);
    KeyPair pair = keyPairGen.generateKeyPair();

    RsaPrivateKeyAdapter adapter = new RsaPrivateKeyAdapter(pair.getPrivate());
    byte[] originalAesKey = "1234567890123456".getBytes();

    Cipher cipher = Cipher.getInstance("RSA/ECB/OAEPWithSHA-256AndMGF1Padding");
    cipher.init(Cipher.ENCRYPT_MODE, pair.getPublic());
    String encryptedKeyBase64 = Base64.getEncoder().encodeToString(cipher.doFinal(originalAesKey));

    byte[] decryptedKey = adapter.decryptKey(encryptedKeyBase64);
    assertArrayEquals(originalAesKey, decryptedKey);
  }

  @Test
  void shouldThrowBadPaddingExceptionWhenEncryptedKeyIsCorrupted() throws Exception {
    KeyPairGenerator keyPairGen = KeyPairGenerator.getInstance("RSA");
    keyPairGen.initialize(2048);
    KeyPair pair = keyPairGen.generateKeyPair();
    RsaPrivateKeyAdapter adapter = new RsaPrivateKeyAdapter(pair.getPrivate());

    Cipher cipher = Cipher.getInstance("RSA/ECB/OAEPWithSHA-256AndMGF1Padding");
    cipher.init(Cipher.ENCRYPT_MODE, pair.getPublic());
    byte[] encrypted = cipher.doFinal("1234567890123456".getBytes());

    encrypted[encrypted.length - 1] ^= 1;
    String corruptedBase64 = Base64.getEncoder().encodeToString(encrypted);

    assertNotNull(
        assertThrows(
            BadPaddingException.class,
            () -> {
              adapter.decryptKey(corruptedBase64);
            }));
  }

  @Test
  void shouldThrowExceptionWhenInputIsNull() throws Exception {
    KeyPairGenerator keyPairGen = KeyPairGenerator.getInstance("RSA");
    keyPairGen.initialize(2048);
    RsaPrivateKeyAdapter adapter =
        new RsaPrivateKeyAdapter(keyPairGen.generateKeyPair().getPrivate());

    assertNotNull(
        assertThrows(
            NullPointerException.class,
            () -> {
              adapter.decryptKey(null);
            }));
  }

  @Test
  void shouldThrowExceptionWhenInputIsEmptyString() throws Exception {
    KeyPairGenerator keyPairGen = KeyPairGenerator.getInstance("RSA");
    keyPairGen.initialize(2048);
    RsaPrivateKeyAdapter adapter =
        new RsaPrivateKeyAdapter(keyPairGen.generateKeyPair().getPrivate());

    assertNotNull(
        assertThrows(
            Exception.class,
            () -> {
              adapter.decryptKey("");
            }));
  }
}

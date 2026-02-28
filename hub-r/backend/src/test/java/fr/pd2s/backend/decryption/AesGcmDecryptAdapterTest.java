package fr.pd2s.backend.decryption;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import javax.crypto.AEADBadTagException;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.spec.GCMParameterSpec;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AesGcmDecryptAdapterTest {

  private AesGcmDecryptAdapter aesAdapter;
  private byte[] secretKey;
  private byte[] iv;

  @BeforeEach
  void setUp() throws Exception {
    aesAdapter = new AesGcmDecryptAdapter();
    KeyGenerator keyGen = KeyGenerator.getInstance("AES");
    keyGen.init(256);
    secretKey = keyGen.generateKey().getEncoded();
    iv = new byte[12];
  }

  @Test
  void shouldDecryptValidPayload() throws Exception {
    String originalJson = "{\"data\":\"test\"}";
    String encryptedBase64 = encryptData(originalJson, secretKey, iv);

    String result = aesAdapter.decrypt(encryptedBase64, secretKey, iv);
    assertEquals(originalJson, result);
  }

  private String encryptData(String data, byte[] key, byte[] iv) throws Exception {
    Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
    cipher.init(
        Cipher.ENCRYPT_MODE,
        new javax.crypto.spec.SecretKeySpec(key, "AES"),
        new GCMParameterSpec(128, iv));
    byte[] encrypted = cipher.doFinal(data.getBytes(StandardCharsets.UTF_8));
    return Base64.getEncoder().encodeToString(encrypted);
  }

  @Test
  void shouldThrowAEADBadTagExceptionWhenPayloadIsTampered() throws Exception {
    String originalJson = "{\"data\":\"test\"}";
    String encryptedBase64 = encryptData(originalJson, secretKey, iv);

    byte[] encryptedBytes = Base64.getDecoder().decode(encryptedBase64);

    encryptedBytes[encryptedBytes.length / 2] ^= 1;

    String corruptedBase64 = Base64.getEncoder().encodeToString(encryptedBytes);

    assertNotNull(
        assertThrows(
            AEADBadTagException.class,
            () -> {
              aesAdapter.decrypt(corruptedBase64, secretKey, iv);
            }));
  }

  @Test
  void shouldFailWhenIvIsInvalidLength() throws Exception {
    String originalJson = "{\"data\":\"test\"}";
    String encryptedBase64 = encryptData(originalJson, secretKey, iv);

    byte[] badIv = new byte[0];

    assertNotNull(
        assertThrows(
            Exception.class,
            () -> {
              aesAdapter.decrypt(encryptedBase64, secretKey, badIv);
            }));
  }

  @Test
  void shouldFailWhenSymmetricKeyIsWrong() throws Exception {
    String originalJson = "{\"data\":\"test\"}";
    String encryptedBase64 = encryptData(originalJson, secretKey, iv);

    KeyGenerator keyGen = KeyGenerator.getInstance("AES");
    keyGen.init(256);
    byte[] wrongKey = keyGen.generateKey().getEncoded();

    assertNotNull(
        assertThrows(
            AEADBadTagException.class,
            () -> {
              aesAdapter.decrypt(encryptedBase64, wrongKey, iv);
            }));
  }
}

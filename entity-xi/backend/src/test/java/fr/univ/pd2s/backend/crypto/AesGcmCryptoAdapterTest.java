package fr.univ.pd2s.backend.crypto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import fr.univ.pd2s.backend.exception.CryptoException;
import fr.univ.pd2s.backend.model.EncryptionResult;

@ExtendWith(MockitoExtension.class)
public class AesGcmCryptoAdapterTest {
  @Mock private RsaCryptoAdapter rsaAdapter;

  @InjectMocks private AesGcmCryptoAdapter aesService;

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
    String fakeRsaResponse = "mock-rsa-encrypted-key-base64";
    when(rsaAdapter.encryptKey(any(SymmetricKey.class))).thenReturn(fakeRsaResponse);

    String payload = "{\"message\":\"Hello World\"}";

    EncryptionResult result = aesService.encrypt(payload, key);

    assertNotNull(result);
    assertNotNull(result.encryptedPayload());
    assertEquals(fakeRsaResponse, result.encryptedKs());
    assertNotNull(result.encryptedKs());
    assertNotNull(result.iv());

    // Verify that IV is 12 bytes after decoding.
    assertEquals(12, Base64.getDecoder().decode(result.iv()).length);
  }

  @Test
  void testEncrypt_ShouldGenerateUniqueIVs_ForSamePayload() {
    SymmetricKey key = aesService.generateKey();
    String payload = "secret message";
    when(rsaAdapter.encryptKey(any())).thenReturn("mock-key");

    EncryptionResult result1 = aesService.encrypt(payload, key);
    EncryptionResult result2 = aesService.encrypt(payload, key);

    assertNotEquals(result1.iv(), result2.iv());
    assertNotEquals(result1.encryptedPayload(), result2.encryptedPayload());
  }

  @Test
  void testEncrypt_ShouldGenerateUniqueIVs_ForDifferentPayloads() {
    SymmetricKey key = aesService.generateKey();
    String payload1 = "first message";
    String payload2 = "second message";
    when(rsaAdapter.encryptKey(any())).thenReturn("mock-key");

    EncryptionResult result1 = aesService.encrypt(payload1, key);
    EncryptionResult result2 = aesService.encrypt(payload2, key);

    assertNotEquals(result1.iv(), result2.iv());
    assertNotEquals(result1.encryptedPayload(), result2.encryptedPayload());

    // Verify that IV is 12 bytes after decoding.
    assertEquals(12, Base64.getDecoder().decode(result1.iv()).length);
    assertEquals(12, Base64.getDecoder().decode(result2.iv()).length);
  }

  @Test
  void testEncrypt_ShouldGenerateUniqueIVs_ForDifferentKeys() {
    SymmetricKey key1 = aesService.generateKey();
    SymmetricKey key2 = aesService.generateKey();
    String payload = "secret message";
    when(rsaAdapter.encryptKey(any())).thenReturn("mock-key");

    EncryptionResult result1 = aesService.encrypt(payload, key1);
    EncryptionResult result2 = aesService.encrypt(payload, key2);

    assertNotEquals(result1.iv(), result2.iv());
    assertNotEquals(result1.encryptedPayload(), result2.encryptedPayload());
  }

  @Test
  void testEncrypt_PayloadShouldNotBeNull() {
    SymmetricKey key = aesService.generateKey();
    assertThrows(CryptoException.class, () -> aesService.encrypt(null, key));
  }

  @Test
  void testEncrypt_CipherShouldProduceDecryptableData() throws Exception {
    SymmetricKey key = aesService.generateKey();
    String payload = "test message";
    when(rsaAdapter.encryptKey(any())).thenReturn("mock-key");

    EncryptionResult result = aesService.encrypt(payload, key);

    byte[] iv = Base64.getDecoder().decode(result.iv());
    byte[] cipherText = Base64.getDecoder().decode(result.encryptedPayload());

    Cipher decryter = Cipher.getInstance("AES/GCM/NoPadding");
    int tagLength = 128;
    GCMParameterSpec spec = new GCMParameterSpec(tagLength, iv);
    decryter.init(Cipher.DECRYPT_MODE, key.getSecretKey(), spec);

    // Decrypt the ciphertext to verify it was properly encrypted (this will throw if the ciphertext
    // is invalid)
    byte[] decrypted = decryter.doFinal(cipherText);
    String decryptedPayload = new String(decrypted, StandardCharsets.UTF_8);
    assertEquals(
        payload,
        decryptedPayload,
        "If this assertion fails, Hub-R will never be able to decrypt the data properly.");
  }

  @Test
  void testEncrypt_PlaintextShouldNotBeVisibleInCiphertext() {
    SymmetricKey key = aesService.generateKey();
    String payload = "{\"secret\":\"ThisIsAVerySecretMessage\",\"password\":\"SuperSecret123\"}";
    when(rsaAdapter.encryptKey(any())).thenReturn("mock-key");

    EncryptionResult result = aesService.encrypt(payload, key);

    assertFalse(
        result.encryptedPayload().contains("ThisIsAVerySecretMessage"),
        "Ciphertext should not contain plaintext sensitive data");
    assertFalse(
        result.encryptedPayload().contains("SuperSecret123"),
        "Ciphertext should not contain plaintext password");

    assertFalse(
        result.encryptedPayload().contains("secret"),
        "Ciphertext should not contain plaintext field names");
    assertFalse(
        result.encryptedPayload().contains("password"),
        "Ciphertext should not contain plaintext field names");
  }

  @Test
  void testEncrypt_ShouldWrapRSAExceptions() throws Exception {
    SymmetricKey key = aesService.generateKey();
    String payload = "test message";
    when(rsaAdapter.encryptKey(any())).thenThrow(new RuntimeException("RSA encryption failed"));

    assertThrows(CryptoException.class, () -> aesService.encrypt(payload, key));
  }
}

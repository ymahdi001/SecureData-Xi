package fr.pd2s.backend.decryption;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.stereotype.Service;

/**
 * AES-GCM decryption adapter for Hub R.
 *
 * <p>Implements {@link SymmetricDecryptService} to decrypt payloads encrypted with AES-GCM.
 * Receives the encrypted payload, AES key, and IV, and returns the original JSON string.
 */
@Service
public class AesGcmDecryptAdapter implements SymmetricDecryptService {

  private static final String ALGORITHM = "AES";
  private static final String TRANSFORMATION = "AES/GCM/NoPadding";
  private static final int TAG_LENGTH = 128;

  /**
   * Decrypts an AES-GCM encrypted payload.
   *
   * @param encryptedPayloadBase64 Base64-encoded AES-GCM encrypted JSON
   * @param aesKey raw AES key bytes
   * @param iv Initialization Vector bytes
   * @return decrypted JSON string
   * @throws Exception if decryption fails
   */
  @Override
  public String decrypt(String encryptedPayloadBase64, byte[] aesKey, byte[] iv) throws Exception {

    SecretKeySpec keySpec = new SecretKeySpec(aesKey, ALGORITHM);

    Cipher aesCipher = Cipher.getInstance(TRANSFORMATION);
    byte[] encryptedPayloadBytes = Base64.getDecoder().decode(encryptedPayloadBase64);
    GCMParameterSpec spec = new GCMParameterSpec(TAG_LENGTH, iv);

    aesCipher.init(Cipher.DECRYPT_MODE, keySpec, spec);
    byte[] decryptedBytes = aesCipher.doFinal(encryptedPayloadBytes);

    return new String(decryptedBytes, StandardCharsets.UTF_8);
  }
}

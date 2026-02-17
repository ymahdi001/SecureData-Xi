package fr.pd2s.backend.decryption;

import org.springframework.stereotype.Service;

/**
 * AES-GCM decryption adapter for Hub R.
 *
 * <p>Implements {@link SymmetricDecryptService} to decrypt payloads encrypted with AES-GCM.
 * Receives the encrypted payload, AES key, and IV, and returns the original JSON string.
 */
@Service
public class AesGcmDecryptAdapter implements SymmetricDecryptService {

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

    return null; // TODO
  }
}

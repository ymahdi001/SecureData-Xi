package fr.pd2s.backend.decryption;

import java.security.PrivateKey;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * RSA decryption adapter for Hub R.
 *
 * <p>Decrypts AES keys that were encrypted with R's RSA public key. Part of the hybrid decryption
 * workflow: the AES key is needed to decrypt the actual payloads stored in Xi nodes.
 *
 * <p>The RSA private key can be injected or loaded from a Base64 string.
 */
@RequiredArgsConstructor
@Service
public class RsaPrivateKeyAdapter implements AsymmetricDecryptService {

  /** Hub R's RSA private key, injected via constructor or configuration. */
  private final PrivateKey privateKey;

  /**
   * Decrypts a symmetric AES key using R's RSA private key.
   *
   * @param encryptedKeyBase64 AES key encrypted with RSA (Base64)
   * @return raw AES key bytes
   * @throws Exception if decryption fails
   */
  @Override
  public byte[] decryptKey(String encryptedKeyBase64) throws Exception {
    return null; // TODO: implement RSA decryption using privateKey
  }
}

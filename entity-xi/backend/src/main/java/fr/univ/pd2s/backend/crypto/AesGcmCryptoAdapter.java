package fr.univ.pd2s.backend.crypto;

import fr.univ.pd2s.backend.model.EncryptionResult;
import org.springframework.stereotype.Service;

/**
 * AES-GCM implementation of {@link SymmetricCryptoService}.
 *
 * <p>Provides authenticated symmetric encryption for JSON payloads using AES in GCM mode as part of
 * the hybrid encryption architecture.
 */
@Service
public class AesGcmCryptoAdapter implements SymmetricCryptoService {

  /** Cipher transformation used for AES-GCM. */
  private static final String TRANSFORMATION = "AES/GCM/NoPadding";

  /** AES key size in bits. */
  private static final int KEY_SIZE = 256;

  /** Recommended IV size for AES-GCM (in bytes). */
  private static final int IV_SIZE = 12;

  /** Authentication tag length (in bits). */
  private static final int TAG_LENGTH = 128;

  /** GCM IV length (in bytes). */
  private static final int GCM_IV_LENGTH = 12;

  /**
   * Generates a new random AES symmetric key.
   *
   * @return a newly generated AES key
   * @throws Exception if key generation fails
   */
  @Override
  public SymmetricKey generateKey() throws Exception {
    return null; // TODO
  }

  /**
   * Encrypts a JSON payload using AES-GCM.
   *
   * @param plainText the JSON payload in clear text
   * @param key the symmetric AES key
   * @return encryption result containing encrypted data and IV
   * @throws Exception if encryption fails
   */
  @Override
  public EncryptionResult encrypt(String plainText, SymmetricKey key) throws Exception {
    return new EncryptionResult("dfdf", "dffdf", "dfdfdfdfd"); // TODO
  }
}

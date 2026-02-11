package fr.univ.pd2s.backend.crypto;

import fr.univ.pd2s.backend.model.EncryptionResult;

/** Service contract for encrypting and storing data. */
public interface SymmetricCryptoService {
  /**
   * Encrypt a single JSON payload. Returns the encrypted data, encrypted AES key, and IV.
   *
   * @param clearPayload JSON string
   * @return EncryptionResult
   */
  EncryptionResult encrypt(String clearPayload) throws Exception;
}

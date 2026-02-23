package fr.univ.pd2s.backend.crypto;

import fr.univ.pd2s.backend.model.EncryptionResult;

/**
 * Service contract for symmetric cryptographic operations.
 *
 * <p>This service is responsible for generating symmetric encryption keys and encrypting JSON
 * payloads using AES as part of the hybrid encryption architecture.
 *
 * <p>It is used during data ingestion to encrypt sensitive JSON data before it is sent to
 * distributed storage nodes (Xi).
 *
 * <p>The generated symmetric keys are intended to be protected using asymmetric encryption (RSA) so
 * that only entity R can decrypt them.
 */
public interface SymmetricCryptoService {

  /**
   * Generates a new random symmetric key for AES encryption.
   *
   * <p>A fresh key should be generated for each dataset or upload to ensure confidentiality and
   * limit the impact of key compromise.
   *
   * @return a newly generated symmetric key
   * @throws Exception if key generation fails
   */
  SymmetricKey generateKey() throws Exception;

  /**
   * Encrypts a JSON payload using the provided symmetric key.
   *
   * <p>The implementation is expected to:
   *
   * <ul>
   *   <li>Generate a secure random initialization vector (IV)
   *   <li>Encrypt the payload using AES
   *   <li>Return both the encrypted data and the IV
   * </ul>
   *
   * @param clearPayload the JSON payload in clear text
   * @param key the symmetric key used for encryption
   * @return an {@link EncryptionResult} containing the encrypted payload and IV
   * @throws Exception if encryption fails
   */
  EncryptionResult encrypt(String clearPayload, SymmetricKey key) throws Exception;
}

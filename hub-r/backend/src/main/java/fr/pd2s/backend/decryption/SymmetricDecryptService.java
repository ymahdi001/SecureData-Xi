package fr.pd2s.backend.decryption;

/**
 * Service for decrypting AES-encrypted payloads using symmetric keys (AES-GCM).
 *
 * <p>
 * Part of the Hub R decryption workflow. Receives the encrypted payload,
 * the AES key, and the IV, and returns the original JSON data.
 * </p>
 */
public interface SymmetricDecryptService {

    /**
     * Decrypts an AES-encrypted payload.
     *
     * @param encryptedPayload Base64-encoded AES-encrypted JSON
     * @param aesKey AES key bytes
     * @param iv Initialization Vector bytes
     * @return Decrypted JSON string
     * @throws Exception if decryption fails
     */
    String decrypt(String encryptedPayload, byte[] aesKey, byte[] iv) throws Exception;
}

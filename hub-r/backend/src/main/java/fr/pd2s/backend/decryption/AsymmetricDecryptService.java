package fr.pd2s.backend.decryption;

/**
 * Service for decrypting AES keys using the RSA private key of Hub R.
 *
 * <p>
 * Part of the Hub R hybrid decryption workflow. Receives the AES key
 * encrypted with RSA (Base64), decrypts it using R's private key,
 * and returns the raw AES key bytes for symmetric decryption.
 * </p>
 */
public interface AsymmetricDecryptService {

    /**
     * Decrypts a symmetric AES key using RSA private key.
     *
     * @param encryptedKeyBase64 AES key encrypted with RSA (Base64)
     * @return raw AES key bytes
     * @throws Exception if RSA decryption fails
     */
    byte[] decryptKey(String encryptedKeyBase64) throws Exception;
}

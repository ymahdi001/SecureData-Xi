package fr.univ.pd2s.backend.crypto;

import javax.crypto.SecretKey;

/**
 * Abstraction representing a symmetric encryption key.
 *
 * <p>This interface encapsulates the raw key material used for symmetric encryption (e.g., AES) and
 * provides a minimal access point to the underlying bytes.
 *
 * <p>Using this abstraction instead of raw byte arrays improves encapsulation and allows future
 * extensions such as key identifiers or integration with secure key stores.
 */
public interface SymmetricKey {

  /**
   * Returns the raw bytes of the symmetric key.
   *
   * <p>This method should be used only by cryptographic components that require direct access to
   * the key material.
   *
   * @return the raw key bytes
   */
  byte[] getBytes();

  public SecretKey getSecretKey();
}

package fr.univ.pd2s.backend.crypto;

import javax.crypto.SecretKey;

/**
 * Adapter implementation of {@link SymmetricKey} for AES keys.
 *
 * <p>Wraps a JCA(Java Cryptography Architecture) {@link SecretKey} and exposes it through the
 * {@link SymmetricKey} abstraction used by the crypto layer.
 */
public class AesKeyAdapter implements SymmetricKey {

  /** Underlying JCA AES secret key. */
  private final SecretKey secretKey;

  /**
   * Creates a new adapter wrapping a JCA {@link SecretKey}.
   *
   * @param secretKey the AES secret key to wrap
   */
  public AesKeyAdapter(SecretKey secretKey) {
    this.secretKey = secretKey;
  }

  /**
   * Returns the raw encoded bytes of the AES key.
   *
   * @return raw AES key bytes
   */
  @Override
  public byte[] getBytes() {
    return secretKey.getEncoded();
  }

  /**
   * Returns the underlying JCA {@link SecretKey}.
   *
   * <p>Intended for use by low-level cryptographic components.
   *
   * @return the wrapped {@link SecretKey}
   */
  @Override
  public SecretKey getSecretKey() {
    return secretKey;
  }
}

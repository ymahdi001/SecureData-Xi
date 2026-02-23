package fr.univ.pd2s.backend.exception;

/**
 * Technical exception thrown when a cryptographic operation fails.
 *
 * <p>This exception wraps low-level security exceptions in order to avoid leaking implementation
 * details to upper layers.
 */
public class CryptoException extends RuntimeException {
  public CryptoException(String message, Throwable cause) {
    super(message, cause);
  }

  public CryptoException(String message) {
    super(message);
  }
}

package fr.pd2s.backend.exception;

/**
 * Exception thrown when data integrity verification fails due to checksum mismatch.
 *
 * <p>This indicates that the encrypted data received from Xi nodes may have been tampered with or
 * corrupted during transmission or storage.
 */
public class ChecksumValidationException extends RuntimeException {

  public ChecksumValidationException(String message) {
    super(message);
  }

  public ChecksumValidationException(String message, Throwable cause) {
    super(message, cause);
  }
}

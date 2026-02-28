package fr.univ.pd2s.common_auth.exception;

/**
 * Exception thrown when a JWT is invalid.
 *
 * <p>This can occur if the token has been tampered with has an incorrect signature, or is malformed
 * in any way.
 */
public class InvalidTokenException extends RuntimeException {

  /**
   * @param message the detail message explaining the reason for the exception
   */
  public InvalidTokenException(final String message) {
    super(message);
  }
}

package fr.univ.pd2s.common_auth.exception;

/**
 * Exception thrown when a JWT has expired.
 *
 * <p>This indicates that the token's expiration time has passed, and it is no longer valid for
 * authentication or authorization.
 */
public class TokenExpiredException extends RuntimeException {

  /**
   * @param message the detail message explain why token is considered expired
   */
  public TokenExpiredException(final String message) {
    super(message);
  }
}

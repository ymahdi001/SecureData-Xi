package fr.univ.pd2s.common_auth.exception;

/**
 * Exception thrown when attempting to create a user with a username that already exists in the
 * system.
 *
 * <p>This helps prevent duplicate user accounts with the same username.
 */
public class UsernameAlreadyExistsException extends RuntimeException {

  /**
   * @param username the username that already exists
   */
  public UsernameAlreadyExistsException(final String username) {

    super("Username already exists: " + username);
  }
}

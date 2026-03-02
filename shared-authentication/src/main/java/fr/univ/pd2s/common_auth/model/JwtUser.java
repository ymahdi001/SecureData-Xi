package fr.univ.pd2s.common_auth.model;

/**
 * Interface representing a user for JWT generation and validation.
 *
 * <p>This interface is Spring-independent. It exposes:
 *
 * <ul>
 *   <li>the unique identifier of the user
 *   <li>the username
 *   <li>any roles (optional, default is empty)
 * </ul>
 *
 * <p>It allows JwtService to work with any backend or microservice.
 */
public interface JwtUser {

  /**
   * Returns the unique identifier of the user.
   *
   * @return user ID as a string
   */
  String getId();

  /**
   * Returns the username of the user.
   *
   * @return username as a string
   */
  String getUsername();

  /**
   * Returns the roles assigned to the user.
   *
   * <p>Default implementation returns an empty array.
   *
   * @return array of role names
   */
  default String[] getRoles() {
    return new String[0]; // override if necessary
  }
}

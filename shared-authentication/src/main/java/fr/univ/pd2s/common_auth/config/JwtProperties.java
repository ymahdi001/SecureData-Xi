package fr.univ.pd2s.common_auth.config;

/**
 * Configuration properties for JWT (JSON Web Token) handling.
 *
 * <p>This class holds the secret key used for signing tokens and the expiration time (in
 * milliseconds) for generated tokens.
 *
 * <p>It is intended to be used by the JwtService or any component that needs to generate or
 * validate JWTs in a consistent way.
 */
public class JwtProperties {

  /** Secret key used for signing JWTs. Must be kept confidential. */
  private final String secretKey;

  /** Token expiration time in milliseconds. */
  private final long expiration;

  /**
   * Constructs a JwtProperties object with the given secret key,expiration.
   *
   * @param secretKeyValue the secret key for signing JWTs
   * @param expirationTime the token expiration time in milliseconds
   */
  public JwtProperties(final String secretKeyValue, final long expirationTime) {
    this.secretKey = secretKeyValue;
    this.expiration = expirationTime;
  }

  /**
   * Returns the secret key used for signing JWTs.
   *
   * @return secret key as a string
   */
  public String getSecretKey() {
    return secretKey;
  }

  /**
   * Returns the expiration time for JWTs.
   *
   * @return expiration time in milliseconds
   */
  public long getExpiration() {
    return expiration;
  }
}

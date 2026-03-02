package fr.univ.pd2s.common_auth.service;

import fr.univ.pd2s.common_auth.exception.InvalidTokenException;
import fr.univ.pd2s.common_auth.exception.TokenExpiredException;
import fr.univ.pd2s.common_auth.model.JwtUser;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.security.Key;
import java.util.Base64;
import java.util.Date;
import java.util.Map;
import java.util.function.Function;

/**
 * Service class for handling JSON Web Tokens (JWT).
 *
 * <p>This service is responsible for:
 *
 * <ul>
 *   <li>Generating JWT tokens for users
 *   <li>Validating JWT tokens (checking username and expiration)
 *   <li>Extracting claims from JWT tokens, such as the username, roles, or id
 *   <li>Completely framework-agnostic (no Spring dependencies)
 * </ul>
 *
 * <p>The token can be used in a stateless RESTAPI setup or any backend service.
 */
public final class JwtService {

  /** Key used to sign JWTs. Must be kept secret. */
  private final Key signingKey;

  /** JWT expiration time in milliseconds. */
  private final long jwtExpirationMs;

  /**
   * Constructor for JwtService.
   *
   * @param base64SecretKey Secret key encoded in Base64
   * @param jwtExpirationMs Expiration time in milliseconds
   */
  public JwtService(final String base64SecretKey, final long jwtExpirationMs) {

    this.signingKey = Keys.hmacShaKeyFor(Base64.getDecoder().decode(base64SecretKey));
    this.jwtExpirationMs = jwtExpirationMs;
  }

  /**
   * Generate a JWT token for the given user without extra claims.
   *
   * @param user the JwtUser
   * @return JWT token string
   */
  public String generateToken(final JwtUser user) {
    return generateToken(user, Map.of());
  }

  /**
   * Generate a JWT token for the given user with extra claims.
   *
   * @param user the JwtUser
   * @param extraClaims extra claims to include in the token
   * @return JWT token string
   */
  public String generateToken(final JwtUser user, Map<String, Object> extraClaims) {
    return Jwts.builder()
        .setClaims(extraClaims)
        .setSubject(user.getUsername())
        .claim("id", user.getId())
        .claim("roles", user.getRoles())
        .setIssuedAt(new Date())
        .setExpiration(new Date(System.currentTimeMillis() + jwtExpirationMs))
        .signWith(signingKey)
        .compact();
  }

  /**
   * Extract the username (subject) from a JWT token.
   *
   * @param token JWT token string
   * @return username (subject)
   * @throws TokenExpiredException if the token has expired
   * @throws InvalidTokenException if the token is invalid
   */
  public String extractUsername(final String token) {
    return extractClaim(token, Claims::getSubject);
  }

  /**
   * Extract a custom claim from the JWT token.
   *
   * @param token JWT token string
   * @param claimsResolver function to extract the claim
   * @param <T> type of the claim
   * @return claim value
   */
  public <T> T extractClaim(final String token, final Function<Claims, T> claimsResolver) {
    return claimsResolver.apply(extractAllClaims(token));
  }

  /**
   * Extract all claims from a JWT token.
   *
   * @param token JWT token string
   * @return Claims object
   */
  private Claims extractAllClaims(final String token) {
    if (token == null || token.isBlank()) {
      throw new InvalidTokenException("Token is null or empty");
    }

    try {
      return Jwts.parserBuilder().setSigningKey(signingKey).build().parseClaimsJws(token).getBody();
    } catch (ExpiredJwtException e) {
      throw new TokenExpiredException("Token has expired");
    } catch (Exception e) {
      throw new InvalidTokenException("Token is invalid");
    }
  }

  /**
   * Check if the token is valid for a given JwtUser.
   *
   * @param token JWT token string
   * @param user the JwtUser
   * @return true if valid, false otherwise
   */
  public boolean isTokenValid(final String token, final JwtUser user) {
    try {
      Claims claims = extractAllClaims(token);
      String username = claims.getSubject();
      Date expiration = claims.getExpiration();

      return username != null
          && username.equals(user.getUsername())
          && expiration.after(new Date());
    } catch (TokenExpiredException | InvalidTokenException e) {
      return false;
    }
  }

  /**
   * Check if a token has expired.
   *
   * @param token JWT token string
   * @return true if expired
   */
  private boolean isTokenExpired(String token) {
    return extractClaim(token, Claims::getExpiration).before(new Date());
  }
}

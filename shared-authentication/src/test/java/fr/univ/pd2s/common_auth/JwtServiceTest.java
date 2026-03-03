package fr.univ.pd2s.common_auth;

import static org.junit.jupiter.api.Assertions.*;

import fr.univ.pd2s.common_auth.exception.InvalidTokenException;
import fr.univ.pd2s.common_auth.exception.TokenExpiredException;
import fr.univ.pd2s.common_auth.model.JwtUser;
import fr.univ.pd2s.common_auth.service.JwtService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import java.util.Date;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.*;

class JwtServiceTest {
  private static final String SECRET_KEY = "1fGueh53kT1kT4zUvAn4m5+vZl9D2Z+UcZ7gEdcCqUM=";
  private static final String TEST_EMAIL = "test@example.com";
  private static final String TEST_ID = "user123";
  private static final String[] TEST_ROLES = {"USER"};
  private JwtService jwtService;
  private JwtUser testUser;

  @BeforeEach
  void setUp() {
    long expiration = 1000 * 60 * 60; // 1 hour
    jwtService = new JwtService(SECRET_KEY, expiration);

    testUser = new TestJwtUser(TEST_ID, TEST_EMAIL, TEST_ROLES);
  }

  // ------------------- GENERATION TESTS -------------------
  @Nested
  @DisplayName("Token Generation Tests")
  class GenerateTokenTest {

    @Test
    @DisplayName("Should generate a non-null, non-empty token")
    void shouldGenerateValidToken() {
      String token = jwtService.generateToken(testUser);
      assertNotNull(token);
      assertFalse(token.isEmpty());
    }

    @Test
    @DisplayName("Should include correct claims in token")
    void shouldIncludeClaims() {
      Map<String, Object> extraClaims = Map.of("extra", "claim");
      String token = jwtService.generateToken(testUser, extraClaims);

      Claims claims =
          Jwts.parserBuilder()
              .setSigningKey(Keys.hmacShaKeyFor(Decoders.BASE64.decode(SECRET_KEY)))
              .build()
              .parseClaimsJws(token)
              .getBody();

      assertEquals(TEST_EMAIL, claims.getSubject());
      assertEquals(TEST_ID, claims.get("id"));
      // Reads the "roles" claim from the JWT and converts it to a List
      List<String> roles = claims.get("roles", List.class);
      assertTrue(roles.contains("USER"));
      assertEquals("claim", claims.get("extra"));
    }
  }

  // ------------------- EXTRACTION TESTS -------------------
  @Nested
  @DisplayName("Username Extraction Tests")
  class ExtractUsernameTest {

    @Test
    @DisplayName("Should extract username from valid token")
    void shouldExtractUsername() {
      String token = jwtService.generateToken(testUser);
      String username = jwtService.extractUsername(token);
      assertEquals(TEST_EMAIL, username);
    }

    @Test
    @DisplayName("Should throw TokenExpiredException for expired token")
    void shouldThrowExceptionWhenExpired() {
      // Generate an already expired token
      String expiredToken =
          Jwts.builder()
              .setSubject(testUser.getUsername())
              .claim("id", testUser.getId())
              .claim("roles", testUser.getRoles())
              .setExpiration(new Date(System.currentTimeMillis() - 1000)) // already expired
              .signWith(Keys.hmacShaKeyFor(Decoders.BASE64.decode(SECRET_KEY)))
              .compact();

      Assertions.assertThrows(
          TokenExpiredException.class, () -> jwtService.extractUsername(expiredToken));
    }

    @Test
    @DisplayName("Should throw InvalidTokenException for malformed token")
    void shouldThrowExceptionForInvalidToken() {
      String invalidToken = "abc.def.ghi";
      assertThrows(InvalidTokenException.class, () -> jwtService.extractUsername(invalidToken));
    }
  }

  // ------------------- VALIDATION TESTS -------------------
  @Nested
  @DisplayName("Token Validation Tests")
  class TokenValidationTest {

    @Test
    @DisplayName("Token should be valid for correct user")
    void shouldBeValidForCorrectUser() {
      String token = jwtService.generateToken(testUser);
      assertTrue(jwtService.isTokenValid(token, testUser));
    }

    @Test
    @DisplayName("Token should be invalid for different user")
    void shouldFailForDifferentUser() {
      String token = jwtService.generateToken(testUser);

      JwtUser anotherUser =
          new JwtUser() {
            @Override
            public String getId() {
              return "other123";
            }

            @Override
            public String getUsername() {
              return "another@example.com";
            }
          };

      assertFalse(jwtService.isTokenValid(token, anotherUser));
    }

    @Test
    @DisplayName("Token should be invalid if expired")
    void shouldFailForExpiredToken() throws InterruptedException {
      JwtService shortExpiryService = new JwtService(SECRET_KEY, -1000);
      String token = shortExpiryService.generateToken(testUser);

      assertFalse(shortExpiryService.isTokenValid(token, testUser));
    }
  }

  // ------------------- NEGATIVE TESTS FOR EDGE CASES -------------------
  @Nested
  @DisplayName("Edge Cases")
  class EdgeCaseTests {

    @Test
    @DisplayName("Token validation should throw exception for null token")
    void shouldThrowForNullToken() {
      assertThrows(InvalidTokenException.class, () -> jwtService.extractUsername(null));
      assertFalse(jwtService.isTokenValid(null, testUser));
    }

    @Test
    @DisplayName("Token validation should throw exception for empty token")
    void shouldThrowForEmptyToken() {
      assertThrows(InvalidTokenException.class, () -> jwtService.extractUsername(""));
      assertFalse(jwtService.isTokenValid("", testUser));
    }
  }

  @Test
  @DisplayName("Should throw InvalidTokenException for wrong signature")
  void shouldFailForWrongSignature() {

    String otherSecret = "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa=";

    String token =
        Jwts.builder()
            .setSubject(testUser.getUsername())
            .signWith(Keys.hmacShaKeyFor(Decoders.BASE64.decode(otherSecret)))
            .compact();

    assertThrows(InvalidTokenException.class, () -> jwtService.extractUsername(token));
  }

  @Test
  @DisplayName("Should fail for tampered token")
  void shouldFailForTamperedToken() {

    String token = jwtService.generateToken(testUser);

    // remove signature part
    String tampered = token.substring(0, token.lastIndexOf('.') + 1);

    assertThrows(InvalidTokenException.class, () -> jwtService.extractUsername(tampered));
  }

  static class TestJwtUser implements JwtUser {

    private final String id;
    private final String username;
    private final String[] roles;

    TestJwtUser(String id, String username, String[] roles) {
      this.id = id;
      this.username = username;
      this.roles = roles;
    }

    @Override
    public String getId() {
      return id;
    }

    @Override
    public String getUsername() {
      return username;
    }

    @Override
    public String[] getRoles() {
      return roles;
    }
  }
}

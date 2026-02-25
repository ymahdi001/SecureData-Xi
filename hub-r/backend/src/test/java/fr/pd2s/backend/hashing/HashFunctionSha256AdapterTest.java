package fr.pd2s.backend.hashing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for {@link HashFunctionSha256Adapter}.
 *
 * <p>Verifies that SHA-256 digests are computed correctly and consistently.
 */
class HashFunctionSha256AdapterTest {

  private HashFunctionSha256Adapter hashFunction;

  @BeforeEach
  void setUp() {
    hashFunction = new HashFunctionSha256Adapter();
  }

  @Test
  void shouldProduceExpectedHexDigestForKnownInput() {
    // SHA-256("JohnDoe") = 63d65bfe...
    String result = hashFunction.hash("JohnDoe");
    assertEquals("63d65bfe030ff5cbaac27bb8c9215bf7b1c635b3a8ed7ee9ad45eccf9e4b2e2f", result);
  }

  @Test
  void shouldProduceExpectedHexDigestForCompositeEmailCity() {
    String result = hashFunction.hash("john@example.comParis");
    assertEquals("ab0411ddb87c35073660c43050d44d0016571d5032fc542e0a8397480617e0d8", result);
  }

  @Test
  void shouldProduceLowercaseHexOnly() {
    String result = hashFunction.hash("test");
    assertEquals(64, result.length());
    assertEquals(result, result.toLowerCase());
  }

  @Test
  void shouldProduceDifferentHashesForDifferentInputs() {
    assertNotEquals(hashFunction.hash("JohnDoe"), hashFunction.hash("DoeJohn"));
  }

  @Test
  void shouldBeDeterministic() {
    assertEquals(hashFunction.hash("hello"), hashFunction.hash("hello"));
  }
}

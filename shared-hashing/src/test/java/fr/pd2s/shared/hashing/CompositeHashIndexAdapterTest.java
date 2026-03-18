package fr.pd2s.shared.hashing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Unit tests for {@link CompositeHashIndexAdapter}.
 *
 * <p>Verifies that composite index hashes are generated correctly from clear-text attributes.
 * Uses the shared {@link HashIndexProvider} interface so these tests are framework-agnostic.
 */
@ExtendWith(MockitoExtension.class)
class CompositeHashIndexAdapterTest {

  @Mock private HashIndexProvider hashIndexProvider;

  private CompositeHashIndexAdapter service;

  @BeforeEach
  void setUp() {
    service = new CompositeHashIndexAdapter(hashIndexProvider, new HashFunctionSha256Adapter());
    when(hashIndexProvider.getHashIndexes())
        .thenReturn(List.of(List.of("firstname", "lastname"), List.of("email", "city")));
  }

  @Test
  void shouldGenerateBothIndexesWhenAllFieldsPresent() {
    HashFunctionSha256Adapter hashFn = new HashFunctionSha256Adapter();
    String keyFirstnameLastname = hashFn.hash("firstname_lastname");
    String keyEmailCity = hashFn.hash("email_city");

    Map<String, String> attributes =
        Map.of(
            "firstname", "John",
            "lastname", "Doe",
            "email", "john@example.com",
            "city", "Paris");

    Map<String, String> result = service.generateCompositeIndexes(attributes);

    assertEquals(2, result.size());
    // hashed key = SHA-256("firstname_lastname"), hashed value = SHA-256("johndoe")
    assertEquals(
      "c2713b62c903791bdefc5a6a99df04d4330de491bbc7a0ca6a5007337e4a6028",
        result.get(keyFirstnameLastname));
    // hashed key = SHA-256("email_city"), hashed value = SHA-256("john@example.comparis")
    assertEquals(
      "fb8f752d30a6e1a499edcb36904c92c35ec7f1bef791ce6d10253a185744e116",
        result.get(keyEmailCity));
  }

  @Test
  void shouldSkipIndexWhenAFieldIsMissing() {
    HashFunctionSha256Adapter hashFn = new HashFunctionSha256Adapter();
    String keyFirstnameLastname = hashFn.hash("firstname_lastname");
    String keyEmailCity = hashFn.hash("email_city");

    // lastname is absent → firstname_lastname index must be skipped
    Map<String, String> attributes =
        Map.of("firstname", "John", "email", "john@example.com", "city", "Paris");

    Map<String, String> result = service.generateCompositeIndexes(attributes);

    assertFalse(
        result.containsKey(keyFirstnameLastname),
        "Index must be omitted when a constituent field is absent");
    assertTrue(result.containsKey(keyEmailCity));
  }

  @Test
  void shouldReturnEmptyMapWhenNoFieldMatches() {
    Map<String, String> attributes = Map.of("unknown_field", "value");

    Map<String, String> result = service.generateCompositeIndexes(attributes);

    assertTrue(result.isEmpty());
  }

  @Test
  void shouldProduceDifferentHashesForDifferentValues() {
    HashFunctionSha256Adapter hashFn = new HashFunctionSha256Adapter();
    String keyFirstnameLastname = hashFn.hash("firstname_lastname");

    Map<String, String> attrs1 = Map.of("firstname", "Alice", "lastname", "Smith");
    Map<String, String> attrs2 = Map.of("firstname", "Bob", "lastname", "Smith");

    String hash1 = service.generateCompositeIndexes(attrs1).get(keyFirstnameLastname);
    String hash2 = service.generateCompositeIndexes(attrs2).get(keyFirstnameLastname);

    assertFalse(hash1.equals(hash2), "Different inputs must produce different hashes");
  }

  @Test
  void shouldBeDeterministic() {
    HashFunctionSha256Adapter hashFn = new HashFunctionSha256Adapter();
    String keyFirstnameLastname = hashFn.hash("firstname_lastname");

    Map<String, String> attributes = Map.of("firstname", "John", "lastname", "Doe");

    String hash1 = service.generateCompositeIndexes(attributes).get(keyFirstnameLastname);
    String hash2 = service.generateCompositeIndexes(attributes).get(keyFirstnameLastname);

    assertEquals(hash1, hash2);
  }

  @Test
  void shouldGenerateSameHashRegardlessOfValueCase() {
    HashFunctionSha256Adapter hashFn = new HashFunctionSha256Adapter();
    String keyFirstnameLastname = hashFn.hash("firstname_lastname");

    Map<String, String> attrsUpper = Map.of("firstname", "JOHN", "lastname", "DOE");
    Map<String, String> attrsLower = Map.of("firstname", "john", "lastname", "doe");

    String hashUpper = service.generateCompositeIndexes(attrsUpper).get(keyFirstnameLastname);
    String hashLower = service.generateCompositeIndexes(attrsLower).get(keyFirstnameLastname);

    assertEquals(hashLower, hashUpper);
  }
}

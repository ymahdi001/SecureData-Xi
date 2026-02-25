package fr.pd2s.backend.hashing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import fr.pd2s.backend.config.HashIndexConfig;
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
 * <p>Verifies that composite index hashes are generated correctly from query attributes.
 */
@ExtendWith(MockitoExtension.class)
class CompositeHashIndexAdapterTest {

  @Mock private HashIndexConfig hashIndexConfig;

  private CompositeHashIndexAdapter service;

  @BeforeEach
  void setUp() {
    // Use the real SHA-256 adapter to verify end-to-end hashing
    service = new CompositeHashIndexAdapter(hashIndexConfig, new HashFunctionSha256Adapter());
    when(hashIndexConfig.getHashIndexes())
        .thenReturn(List.of(List.of("firstname", "lastname"), List.of("email", "city")));
  }

  @Test
  void shouldGenerateBothIndexesWhenAllFieldsPresent() {
    Map<String, String> attributes =
        Map.of(
            "firstname", "John",
            "lastname", "Doe",
            "email", "john@example.com",
            "city", "Paris");

    Map<String, String> result = service.generateCompositeIndexes(attributes);

    assertEquals(2, result.size());
    // SHA-256("JohnDoe")
    assertEquals(
        "63d65bfe030ff5cbaac27bb8c9215bf7b1c635b3a8ed7ee9ad45eccf9e4b2e2f",
        result.get("firstname_lastname"));
    // SHA-256("john@example.comParis")
    assertEquals(
        "ab0411ddb87c35073660c43050d44d0016571d5032fc542e0a8397480617e0d8",
        result.get("email_city"));
  }

  @Test
  void shouldSkipIndexWhenAFieldIsMissing() {
    // Only firstname – lastname is absent, so firstname_lastname index must be skipped
    Map<String, String> attributes =
        Map.of("firstname", "John", "email", "john@example.com", "city", "Paris");

    Map<String, String> result = service.generateCompositeIndexes(attributes);

    assertFalse(
        result.containsKey("firstname_lastname"),
        "Index must be omitted when a constituent field is absent");
    assertTrue(result.containsKey("email_city"));
  }

  @Test
  void shouldReturnEmptyMapWhenNoFieldMatches() {
    Map<String, String> attributes = Map.of("unknown_field", "value");

    Map<String, String> result = service.generateCompositeIndexes(attributes);

    assertTrue(result.isEmpty());
  }

  @Test
  void shouldProduceDifferentHashesForDifferentValues() {
    Map<String, String> attrs1 = Map.of("firstname", "Alice", "lastname", "Smith");
    Map<String, String> attrs2 = Map.of("firstname", "Bob", "lastname", "Smith");

    String hash1 = service.generateCompositeIndexes(attrs1).get("firstname_lastname");
    String hash2 = service.generateCompositeIndexes(attrs2).get("firstname_lastname");

    assertFalse(hash1.equals(hash2), "Different inputs must produce different hashes");
  }

  @Test
  void shouldBeDeterministic() {
    Map<String, String> attributes = Map.of("firstname", "John", "lastname", "Doe");

    String hash1 = service.generateCompositeIndexes(attributes).get("firstname_lastname");
    String hash2 = service.generateCompositeIndexes(attributes).get("firstname_lastname");

    assertEquals(hash1, hash2);
  }
}

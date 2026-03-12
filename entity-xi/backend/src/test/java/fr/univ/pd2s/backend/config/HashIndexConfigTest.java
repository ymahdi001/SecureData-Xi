package fr.univ.pd2s.backend.config;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class HashIndexConfigTest {

  // -----------------------------
  // Constants
  // -----------------------------
  private static final List<String> SAMPLE_FIELDS = Arrays.asList("firstname", "lastname", "email");
  private static final List<List<String>> SAMPLE_HASH_INDEXES =
      Arrays.asList(Arrays.asList("firstname", "lastname"), Arrays.asList("email", "city"));

  private HashIndexConfig config;

  @BeforeEach
  void setUp() {
    config = new HashIndexConfig();
  }

  // -----------------------------
  // Fields tests
  // -----------------------------
  @Test
  void shouldSetAndGetFields() {
    config.setFields(SAMPLE_FIELDS);

    List<String> result = config.getFields();
    assertEquals(SAMPLE_FIELDS, result);

    // Ensure immutability of the returned list
    assertThrows(UnsupportedOperationException.class, () -> result.add("city"));
    assertEquals(
        SAMPLE_FIELDS.size(),
        config.getFields().size(),
        "Internal fields list should remain unchanged");
  }

  @Test
  void shouldHandleNullFields() {
    config.setFields(null);

    List<String> result = config.getFields();
    assertNotNull(result, "Fields should not be null even if set to null");
    assertTrue(result.isEmpty(), "Fields list should be empty when set to null");
  }

  // -----------------------------
  // HashIndexes tests
  // -----------------------------
  @Test
  void shouldSetAndGetHashIndexes() {
    config.setHashIndexes(SAMPLE_HASH_INDEXES);

    List<List<String>> result = config.getHashIndexes();
    assertEquals(SAMPLE_HASH_INDEXES, result);

    // Outer list should be unmodifiable
    assertThrows(
        UnsupportedOperationException.class, () -> result.add(Arrays.asList("new", "index")));
    // Inner lists should also be unmodifiable
    assertThrows(UnsupportedOperationException.class, () -> result.get(0).add("newfield"));
  }

  @Test
  void shouldHandleNullHashIndexes() {
    config.setHashIndexes(null);

    List<List<String>> result = config.getHashIndexes();
    assertNotNull(result, "HashIndexes should not be null even if set to null");
    assertTrue(result.isEmpty(), "HashIndexes list should be empty when set to null");
  }

  @Test
  void shouldTestLombokMethods() {
    HashIndexConfig copy = new HashIndexConfig();
    copy.setFields(SAMPLE_FIELDS);
    copy.setHashIndexes(SAMPLE_HASH_INDEXES);

    // Test equals and hashCode
    assertNotEquals(null, copy);
    assertEquals(copy, copy);
    assertEquals(copy.hashCode(), copy.hashCode());

    // Test toString (just call it)
    String str = copy.toString();
    assertNotNull(str);

    // Test canEqual
    assertTrue(copy.canEqual(copy));
  }

  @Test
  void shouldCoverLombokMethods() {
    HashIndexConfig config2 = new HashIndexConfig();

    // equals
    assertEquals(config, config); // o == this branch
    assertNotEquals(config, null); // o == null branch
    assertNotEquals(config, "string"); // instanceof branch
    assertEquals(config, config2); // canEqual branch

    // hashCode
    assertEquals(config.hashCode(), config.hashCode());

    // toString
    assertNotNull(config.toString());

    // canEqual
    assertTrue(config.canEqual(config));
  }

  @Test
  void shouldTestEqualsDifferentValues() {

    HashIndexConfig c1 = new HashIndexConfig();
    HashIndexConfig c2 = new HashIndexConfig();

    c1.setFields(List.of("a"));
    c2.setFields(List.of("b"));

    assertNotEquals(c1, c2);

    c2.setFields(List.of("a"));
    c1.setHashIndexes(List.of(List.of("x")));
    c2.setHashIndexes(List.of(List.of("y")));

    assertNotEquals(c1, c2);
  }

  @Test
  void shouldTestHashCodeWithNulls() {

    HashIndexConfig c1 = new HashIndexConfig();
    HashIndexConfig c2 = new HashIndexConfig();

    assertEquals(c1.hashCode(), c2.hashCode());

    c1.setFields(List.of("a"));
    assertNotEquals(c1.hashCode(), c2.hashCode());
  }
}

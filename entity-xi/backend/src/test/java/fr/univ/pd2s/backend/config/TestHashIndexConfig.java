package fr.univ.pd2s.backend.config;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@ActiveProfiles("test")
@TestPropertySource(
    properties = {
      "hash-index.hash-indexes[0]=firstname, lastname",
      "hash-index.hash-indexes[1]=email, city",
      "hash-index.hash-indexes[2]=phone_number"
    })
public class TestHashIndexConfig {
  @Autowired HashIndexConfig config;

  @Test
  void hashIndexConfig_shouldHaveCorrectNumberOfIndexes() {
    assertEquals(3, config.getHashIndexes().size());
  }

  @Test
  void hashIndexConfig_shouldHaveCorrectIndexesContent() {
    assertEquals("[firstname, lastname]", config.getHashIndexes().get(0).toString());
    assertEquals("[email, city]", config.getHashIndexes().get(1).toString());
    assertEquals("[phone_number]", config.getHashIndexes().get(2).toString());
  }

  @Test
  void testFieldsGetterDefensiveCopy() {
    HashIndexConfig config = new HashIndexConfig();

    List<String> originalFields = Arrays.asList("firstname", "lastname");
    config.setFields(originalFields);

    // Getter returns an unmodifiable copy
    List<String> copy = config.getFields();

    assertEquals(originalFields, copy); // content is same
    assertNotSame(originalFields, copy); // different instance

    // Trying to modify should throw UnsupportedOperationException
    assertThrows(UnsupportedOperationException.class, () -> copy.add("email"));
  }

  @Test
  void testHashIndexesGetterSetterDefensiveCopy() {
    HashIndexConfig config = new HashIndexConfig();

    List<List<String>> originalIndexes =
        Arrays.asList(Arrays.asList("firstname", "lastname"), Arrays.asList("email", "city"));

    config.setHashIndexes(originalIndexes);

    // Getter should return a defensive copy
    List<List<String>> copy = config.getHashIndexes();
    assertEquals(originalIndexes, copy);

    // The returned lists should be unmodifiable
    assertThrows(UnsupportedOperationException.class, () -> copy.add(Collections.emptyList()));
    assertThrows(UnsupportedOperationException.class, () -> copy.get(0).add("phone"));
  }

  @Test
  void testNullFieldsAndIndexes() {
    HashIndexConfig config = new HashIndexConfig();

    // Setting null should initialize empty lists
    config.setFields(null);
    config.setHashIndexes(null);

    assertNotNull(config.getFields());
    assertTrue(config.getFields().isEmpty());

    assertNotNull(config.getHashIndexes());
    assertTrue(config.getHashIndexes().isEmpty());
  }
}

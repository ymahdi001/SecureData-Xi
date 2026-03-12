package fr.pd2s.backend.config;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;

class HashIndexConfigTest {

  @Test
  void testGetFieldsWhenNull() {
    HashIndexConfig config = new HashIndexConfig();
    config.setFields(null);

    // Check that getFields() does not return null
    List<String> fields = config.getFields();
    assertNotNull(fields);
    // Check that the returned list is empty
    assertTrue(fields.isEmpty());
  }

  @Test
  void testSetAndGetFields() {
    HashIndexConfig config = new HashIndexConfig();
    List<String> original = Arrays.asList("firstname", "lastname");
    config.setFields(original);

    // Check that the fields are correctly returned
    List<String> fields = config.getFields();
    assertEquals(original, fields);

    // Check that the returned list is a copy and cannot be modified
    assertThrows(UnsupportedOperationException.class, () -> fields.add("email"));
  }

  @Test
  void testGetHashIndexesWhenNull() {
    HashIndexConfig config = new HashIndexConfig();
    config.setHashIndexes(null);

    // Check that getHashIndexes() does not return null
    List<List<String>> indexes = config.getHashIndexes();
    assertNotNull(indexes);
    // Check that the returned list is empty
    assertTrue(indexes.isEmpty());
  }

  @Test
  void testSetAndGetHashIndexes() {
    HashIndexConfig config = new HashIndexConfig();
    List<List<String>> original = new ArrayList<>();
    original.add(Arrays.asList("firstname", "lastname"));
    original.add(Arrays.asList("email", "city"));

    config.setHashIndexes(original);

    // Check that the hash indexes are correctly returned
    List<List<String>> indexes = config.getHashIndexes();
    assertEquals(original, indexes);

    // Check that the main list is unmodifiable
    assertThrows(UnsupportedOperationException.class, () -> indexes.add(Collections.emptyList()));

    // Check that the sublists are also unmodifiable
    assertThrows(UnsupportedOperationException.class, () -> indexes.get(0).add("newField"));
  }

  @Test
  void testSetHashIndexesWithEmptyList() {
    HashIndexConfig config = new HashIndexConfig();
    config.setHashIndexes(Collections.emptyList());

    // Check that getHashIndexes() returns an empty list
    List<List<String>> indexes = config.getHashIndexes();
    assertNotNull(indexes);
    assertTrue(indexes.isEmpty());
  }
}

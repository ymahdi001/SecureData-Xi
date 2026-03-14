package fr.univ.pd2s.backend.model;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;

class EncryptedDataTest {

  @Test
  void testBuilderAndGetters() {
    Map<String, String> indexMap = new HashMap<>();
    indexMap.put("key1", "value1");
    Instant now = Instant.now();

    EncryptedData data =
        EncryptedData.builder()
            .id("123")
            .tag("test-tag")
            .indexHash(indexMap)
            .encryptedPayload("payload")
            .encryptedKs("ks")
            .iv("iv")
            .createdAt(now)
            .build();

    // Vérifications
    assertEquals("123", data.getId());
    assertEquals("test-tag", data.getTag());
    assertEquals("payload", data.getEncryptedPayload());
    assertEquals("ks", data.getEncryptedKs());
    assertEquals("iv", data.getIv());
    assertEquals(now, data.getCreatedAt());
    assertEquals(indexMap, data.getIndexHash());

    // Verify that the returned Map is immutable
    assertThrows(
        UnsupportedOperationException.class, () -> data.getIndexHash().put("key2", "value2"));
  }

  @Test
  void testSetters() {
    EncryptedData data = new EncryptedData();

    Map<String, String> map = new HashMap<>();
    map.put("a", "1");
    data.setIndexHash(map);

    data.setId("id2");
    data.setTag("tag2");
    data.setEncryptedPayload("payload2");
    data.setEncryptedKs("ks2");
    data.setIv("iv2");
    Instant now = Instant.now();
    data.setCreatedAt(now);

    assertEquals("id2", data.getId());
    assertEquals("tag2", data.getTag());
    assertEquals("payload2", data.getEncryptedPayload());
    assertEquals("ks2", data.getEncryptedKs());
    assertEquals("iv2", data.getIv());
    assertEquals(now, data.getCreatedAt());
    assertEquals(map, data.getIndexHash());
  }

  @Test
  void testNullIndexHashAndCreatedAt() {
    EncryptedData data = EncryptedData.builder().indexHash(null).createdAt(null).build();

    // indexHash must be empty, not null
    assertNotNull(data.getIndexHash());
    assertTrue(data.getIndexHash().isEmpty());

    // createdAt must be initialized at a time close to now
    assertNotNull(data.getCreatedAt());
    assertTrue(Instant.now().minusSeconds(5).isBefore(data.getCreatedAt()));
  }

  @Test
  void testSetIndexHashNull() {
    EncryptedData data = new EncryptedData();

    data.setIndexHash(null);

    assertNotNull(data.getIndexHash());
    assertTrue(data.getIndexHash().isEmpty());
  }

  @Test
  void testGetIndexHashWhenInternalNull() {
    EncryptedData data = new EncryptedData();

    data.setIndexHash(null);

    Map<String, String> map = data.getIndexHash();

    assertNotNull(map);
    assertTrue(map.isEmpty());
  }

  @Test
  void testSetIndexHashWithNull() {
    EncryptedData data = new EncryptedData();

    data.setIndexHash(null);

    Map<String, String> result = data.getIndexHash();

    assertNotNull(result);
    assertTrue(result.isEmpty());
  }
}

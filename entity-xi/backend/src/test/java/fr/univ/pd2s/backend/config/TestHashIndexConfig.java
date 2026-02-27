package fr.univ.pd2s.backend.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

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
}

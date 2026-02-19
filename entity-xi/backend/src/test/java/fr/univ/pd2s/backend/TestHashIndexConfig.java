package fr.univ.pd2s.backend;

import static org.junit.jupiter.api.Assertions.assertEquals;

import fr.univ.pd2s.backend.config.HashIndexConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(
    properties = {
      "hash-index.hash-indexes[0]=firstname, lastname",
      "hash-index.hash-indexes[1]=email, city"
    })
public class TestHashIndexConfig {
  @Autowired HashIndexConfig config;

  @Test
  void test() {
    System.out.print(config.getHashIndexes().toString());
    assertEquals(2, config.getHashIndexes().size());
  }
}

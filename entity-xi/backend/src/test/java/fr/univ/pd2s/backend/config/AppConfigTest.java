package fr.univ.pd2s.backend.config;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(classes = AppConfig.class)
class AppConfigTest {

  @Autowired private HashIndexConfig hashIndexConfig;

  @Test
  void contextLoads() {
    // Check that the HashIndexConfig bean is created successfully
    assertNotNull(hashIndexConfig);
  }

  @Test
  void fieldsAreLoaded() {
    // Verify that the 'fields' list is loaded from the properties file
    List<String> fields = hashIndexConfig.getFields();
    assertNotNull(fields, "The 'fields' property should be loaded");
    // Optional: check that the list is not empty
    assertFalse(fields.isEmpty(), "The 'fields' list should not be empty");
  }

  @Test
  void hashIndexesAreLoaded() {
    // Verify that the 'hashIndexes' list of lists is loaded
    List<List<String>> hashIndexes = hashIndexConfig.getHashIndexes();
    assertNotNull(hashIndexes, "The 'hashIndexes' property should be loaded");
    // Optional: check at least one sublist exists
    assertFalse(hashIndexes.isEmpty(), "The 'hashIndexes' list should not be empty");
  }
}

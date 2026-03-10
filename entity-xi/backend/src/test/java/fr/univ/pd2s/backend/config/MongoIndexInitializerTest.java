package fr.univ.pd2s.backend.config;

import static org.mockito.Mockito.*;

import fr.univ.pd2s.backend.common.HashFunction;
import fr.univ.pd2s.backend.model.EncryptedData;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.boot.ApplicationArguments;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.IndexOperations;

class MongoIndexInitializerTest {

  @Test
  void shouldCreateIndexesWhenConfigurationIsValid() {

    // Mock MongoDB components
    MongoTemplate mongoTemplate = mock(MongoTemplate.class);
    IndexOperations indexOperations = mock(IndexOperations.class);

    // Mock dependencies
    HashFunction hashFunction = mock(HashFunction.class);
    HashIndexConfig hashIndexConfig = mock(HashIndexConfig.class);
    ApplicationArguments args = mock(ApplicationArguments.class);

    // Configure MongoTemplate behavior
    when(mongoTemplate.indexOps(EncryptedData.class)).thenReturn(indexOperations);

    // Simulate composite indexes from configuration
    List<List<String>> indexes = List.of(List.of("firstName"), List.of("firstName", "lastName"));

    when(hashIndexConfig.getHashIndexes()).thenReturn(indexes);

    // Simulate hash generation
    when(hashFunction.hash(anyString())).thenReturn("hashedField");

    MongoIndexInitializer initializer =
        new MongoIndexInitializer(mongoTemplate, hashIndexConfig, hashFunction);

    // Execute the initializer
    initializer.run(args);

    // Verify that MongoDB index operations were called
    verify(mongoTemplate).indexOps(EncryptedData.class);

    // Verify that indexes were created
    verify(indexOperations, atLeastOnce()).createIndex(any());
  }

  @Test
  void shouldOnlyCreateTagIndexWhenNoCompositeIndexesConfigured() {

    MongoTemplate mongoTemplate = mock(MongoTemplate.class);
    IndexOperations indexOperations = mock(IndexOperations.class);

    HashFunction hashFunction = mock(HashFunction.class);
    HashIndexConfig hashIndexConfig = mock(HashIndexConfig.class);
    ApplicationArguments args = mock(ApplicationArguments.class);

    when(mongoTemplate.indexOps(EncryptedData.class)).thenReturn(indexOperations);

    // No composite indexes defined
    when(hashIndexConfig.getHashIndexes()).thenReturn(List.of());

    MongoIndexInitializer initializer =
        new MongoIndexInitializer(mongoTemplate, hashIndexConfig, hashFunction);

    initializer.run(args);

    // Only the "tag" index should be created
    verify(indexOperations, times(1)).createIndex(any());
  }
}

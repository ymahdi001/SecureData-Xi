package fr.univ.pd2s.backend.config;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.univ.pd2s.backend.model.User;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.IndexInfo;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class UserIndexInitializerTest {

  @Autowired private MongoTemplate mongoTemplate;
  private static final String NON_EXISTENT_INDEX = "idx_non_existent";

  @Test
  void testUsernameIndexCreated() {
    List<IndexInfo> indexes = mongoTemplate.indexOps(User.class).getIndexInfo();

    // Check that the real username index exists
    boolean hasUsernameIndex =
        indexes.stream()
            .anyMatch(idx -> UserIndexInitializer.USERNAME_INDEX_NAME.equals(idx.getName()));

    assertTrue(hasUsernameIndex, "The unique index on username should exist");
  }

  @Test
  void testNonExistentIndex() {
    List<IndexInfo> indexes = mongoTemplate.indexOps(User.class).getIndexInfo();

    // Check that a fake index does NOT exist
    boolean hasFakeIndex =
        indexes.stream().anyMatch(idx -> NON_EXISTENT_INDEX.equals(idx.getName()));

    assertFalse(hasFakeIndex, "A non-existent index should not be found");
  }

  @Test
  void usernameIndexShouldBeUnique() {
    List<IndexInfo> indexes = mongoTemplate.indexOps(User.class).getIndexInfo();

    IndexInfo usernameIndex =
        indexes.stream()
            .filter(idx -> UserIndexInitializer.USERNAME_INDEX_NAME.equals(idx.getName()))
            .findFirst()
            .orElseThrow();

    assertTrue(usernameIndex.isUnique(), "Username index should be unique");
  }

  @Test
  void usernameIndexShouldBeOnUsernameField() {
    List<IndexInfo> indexes = mongoTemplate.indexOps(User.class).getIndexInfo();

    IndexInfo usernameIndex =
        indexes.stream()
            .filter(idx -> UserIndexInitializer.USERNAME_INDEX_NAME.equals(idx.getName()))
            .findFirst()
            .orElseThrow();

    boolean containsUsernameField =
        usernameIndex.getIndexFields().stream()
            .anyMatch(field -> User.FIELD_USERNAME.equals(field.getKey()));

    assertTrue(containsUsernameField, "Index should be created on username field");
  }

  @Test
  void usernameIndexShouldBeAscending() {
    List<IndexInfo> indexes = mongoTemplate.indexOps(User.class).getIndexInfo();

    IndexInfo usernameIndex =
        indexes.stream()
            .filter(idx -> UserIndexInitializer.USERNAME_INDEX_NAME.equals(idx.getName()))
            .findFirst()
            .orElseThrow();

    boolean ascending =
        usernameIndex.getIndexFields().stream()
            .anyMatch(field -> field.getDirection().isAscending());

    assertTrue(ascending, "Username index should be ascending");
  }

  @Test
  void usernameIndexShouldExistOnlyOnce() {
    List<IndexInfo> indexes = mongoTemplate.indexOps(User.class).getIndexInfo();

    long count =
        indexes.stream()
            .filter(idx -> UserIndexInitializer.USERNAME_INDEX_NAME.equals(idx.getName()))
            .count();

    assertTrue(count == 1, "Username index should exist only once");
  }

  @Test
  void userCollectionShouldHaveIndexes() {
    List<IndexInfo> indexes = mongoTemplate.indexOps(User.class).getIndexInfo();

    assertFalse(indexes.isEmpty(), "User collection should contain indexes");
  }
}

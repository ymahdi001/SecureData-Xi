package fr.univ.pd2s.backend.config;

import fr.univ.pd2s.backend.model.User;
import org.apache.logging.log4j.internal.annotation.SuppressFBWarnings;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.Index;
import org.springframework.data.mongodb.core.index.IndexOperations;
import org.springframework.stereotype.Component;

@Component

@SuppressFBWarnings("EI_EXPOSE_REP2")
public class UserIndexInitializer implements ApplicationRunner {

  private final MongoTemplate mongoTemplate;
  public static final String USERNAME_INDEX_NAME = "idx_username_unique";

  public UserIndexInitializer(MongoTemplate mongoTemplate) {
    this.mongoTemplate = mongoTemplate;
  }

  @Override
  public void run(ApplicationArguments args) {
    IndexOperations indexOps = mongoTemplate.indexOps(User.class);

    // Creating a unique index on the "username" field
    Index usernameIndex =
        new Index().on(User.FIELD_USERNAME, Sort.Direction.ASC).unique().named(USERNAME_INDEX_NAME);

    indexOps.createIndex(usernameIndex);

    System.out.println("Unique index created on username for User collection");
  }
}

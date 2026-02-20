package fr.univ.pd2s.backend.config;

import fr.univ.pd2s.backend.model.EncryptedData;
import java.util.List;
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
@Profile("!test")
/* SpotBugs reports EI_EXPOSE_REP2 for mongoTemplate,
 * but it's a Spring singleton bean and safe to store, so the warning is suppressed.
 */
@SuppressFBWarnings("EI_EXPOSE_REP2")
public class MongoIndexInitializer implements ApplicationRunner {

  private final MongoTemplate mongoTemplate;
  private final List<List<String>> hashIndexes;

  public MongoIndexInitializer(MongoTemplate mongoTemplate, HashIndexConfig hashIndexConfig) {
    this.mongoTemplate = mongoTemplate;
    this.hashIndexes = hashIndexConfig.getHashIndexes();
  }

  @Override
  public void run(ApplicationArguments args) {
    IndexOperations indexOps = mongoTemplate.indexOps(EncryptedData.class);
    indexOps.createIndex(new Index().on("tag", Sort.Direction.ASC));

    // Dynamic indexes on indexHash for each composite index defined in the config file
    for (List<String> composite : this.hashIndexes) {
      String hashFieldName = "h_" + String.join("_", composite);

      Index index =
          new Index()
              .on("indexHash." + hashFieldName, Sort.Direction.ASC)
              .named("idx_" + hashFieldName);

      indexOps.createIndex(index);
    }

    System.out.println("Indexes initialized for EncryptedData");
  }
}

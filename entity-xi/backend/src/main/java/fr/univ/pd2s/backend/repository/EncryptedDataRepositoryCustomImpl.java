package fr.univ.pd2s.backend.repository;

import fr.univ.pd2s.backend.model.EncryptedData;
import java.util.List;
import java.util.Map;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;

/** Custom repository implementation for EncryptedData. */
@Repository
public class EncryptedDataRepositoryCustomImpl implements EncryptedDataRepositoryCustom {
  MongoTemplate mongoTemplate;

  public EncryptedDataRepositoryCustomImpl(MongoTemplate mongoTemplate) {
    this.mongoTemplate = mongoTemplate;
  }

  public List<String> findDistinctTags() {
    return mongoTemplate.findDistinct(new Query(), "tag", "encrypted_data", String.class);
  }

  public List<EncryptedData> searchByHashedIndexes(Map<String, String> indexHash) {
    Query query = new Query();
    indexHash.forEach(
        (attribute, hashedValue) -> {
          query.addCriteria(Criteria.where("indexHash." + attribute).is(hashedValue));
        });
    return mongoTemplate.find(query, EncryptedData.class);
  }
}

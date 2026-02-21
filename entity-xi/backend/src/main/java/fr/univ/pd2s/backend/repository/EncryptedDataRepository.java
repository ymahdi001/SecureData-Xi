package fr.univ.pd2s.backend.repository;

import fr.univ.pd2s.backend.model.EncryptedData;
import java.util.List;
import java.util.Map;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface EncryptedDataRepository extends MongoRepository<EncryptedData, String> {
  List<EncryptedData> findByIndexHash(Map<String, String> indexHash);

  /**
   * Find all documents by tag.
   */
  List<EncryptedData> findByTag(String tag);
}

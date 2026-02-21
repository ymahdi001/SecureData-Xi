package fr.univ.pd2s.backend;

import fr.univ.pd2s.backend.model.EncryptedData;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EncryptedDataRepository extends MongoRepository<EncryptedData, String> {

  /**
   * Find all documents by tag.
   */
  List<EncryptedData> findByTag(String tag);
}

package fr.univ.pd2s.backend;

import fr.univ.pd2s.backend.model.EncryptedData;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EncryptedDataRepository extends MongoRepository<EncryptedData, String> {

  /**
   * Find encrypted data by ID (hash).
   *
   * @param id the document ID
   * @return optional encrypted data
   */
  Optional<EncryptedData> findById(String id);

  /**
   * Delete encrypted data by ID (hash).
   *
   * @param id the document ID
   */
  void deleteById(String id);
}

package fr.univ.pd2s.backend.repository;

import fr.univ.pd2s.backend.model.EncryptedData;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EncryptedDataRepository
    extends MongoRepository<EncryptedData, String>, EncryptedDataRepositoryCustom {
  /**
   * Delete all documents with the specified tag.
   *
   * @param tag the tag to filter documents for deletion
   * @return the number of deleted documents
   */
  long deleteByTag(String tag);
}

package fr.univ.pd2s.backend.repository;

import fr.univ.pd2s.backend.model.EncryptedData;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Repository;

/** Custom repository interface for EncryptedData. */
@Repository
public interface EncryptedDataRepositoryCustom {
  /**
   * Find all distinct tags stored in the database.
   *
   * @return a list of unique tags
   */
  public List<String> findDistinctTags();

  /**
   * Search for encrypted data entries that match any of the provided hashed indexes.
   *
   * @param indexHash a map of attribute names to their corresponding hashed index values, used for
   *     searching encrypted data without revealing the underlying content
   * @return a list of EncryptedData entries that match the given hashed indexes
   */
  public List<EncryptedData> searchByHashedIndexes(Map<String, String> indexHash);
}

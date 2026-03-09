package fr.univ.pd2s.backend.service;

import fr.univ.pd2s.backend.common.IndexHashService;
import fr.univ.pd2s.backend.crypto.SymmetricCryptoService;
import fr.univ.pd2s.backend.crypto.SymmetricKey;
import fr.univ.pd2s.backend.mapper.EncryptionMapper;
import fr.univ.pd2s.backend.model.EncryptedData;
import fr.univ.pd2s.backend.model.EncryptionBatchRequest;
import fr.univ.pd2s.backend.model.EncryptionResult;
import fr.univ.pd2s.backend.repository.EncryptedDataRepository;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.TreeSet;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.internal.annotation.SuppressFBWarnings;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service for encrypting, storing, and searching encrypted data.
 *
 * <p>Provides methods to:
 *
 * <ul>
 *   <li>Encrypt batches of JSON payloads using AES-GCM.
 *   <li>Encrypt AES keys with R's RSA public key.
 *   <li>Generate hashed indexes for secure searching.
 *   <li>Store encrypted data in distributed nodes (Xi).
 *   <li>Search stored data by hashed indexes without revealing the underlying content.
 * </ul>
 */
@Service
@RequiredArgsConstructor
@SuppressFBWarnings("EI_EXPOSE_REP2")
public class EncryptedDataService {

  private static final Logger log = LoggerFactory.getLogger(EncryptedDataService.class);

  private final SymmetricCryptoService symmetricCryptoService;
  private final IndexHashService indexHashService;
  private final EncryptionMapper encryptionMapper;
  private final EncryptedDataRepository repository;

  /**
   * Encrypts and stores a batch of payloads.
   *
   * <p>Workflow:
   *
   * <ol>
   *   <li>Remove duplicated data in request.
   *   <li>Generate hashed indexes from clear attributes.
   *   <li>Convert payload back to JSON.
   *   <li>Generate a new AES key.
   *   <li>Encrypt the JSON payload using AES-GCM.
   *   <li>Encrypt the AES key using RSA public key of entity R.
   *   <li>Map results to {@link EncryptedData} entity and persist.
   * </ol>
   *
   * While duplicata are removed from the request, duplicated data may still end up in the database
   * if two different requests with the same tag hold the same data.
   *
   * @param request batch of payloads to encrypt and store
   */
  public void encryptAndStoreBatch(EncryptionBatchRequest request) {
    Set<Map<String, String>> nonEncryptedDataSet =
        new TreeSet<>(
            (Map<String, String> e1, Map<String, String> e2) -> {
              if (e1.size() != e2.size()) return e1.size() - e2.size();
              for (Entry<String, String> entryE1 : e1.entrySet()) {
                if (!e2.containsKey(entryE1.getKey())) return -1;
                int tmp = entryE1.getValue().compareTo(e2.get(entryE1.getKey()));
                if (tmp != 0) return tmp;
              }
              return 0;
            });
    nonEncryptedDataSet.addAll(request.listNonEncryptedData());

    for (Map<String, String> attributes : nonEncryptedDataSet) {
      try {
        Map<String, String> indexHash = indexHashService.generateCompositeIndexes(attributes);
        if (indexHash.isEmpty()) continue;
        String payloadJson = encryptionMapper.toJson(attributes);
        SymmetricKey aesKey = symmetricCryptoService.generateKey();
        EncryptionResult aesResult = symmetricCryptoService.encrypt(payloadJson, aesKey);

        EncryptedData encryptedData =
            encryptionMapper.toEncryptedData(aesResult, request.tag(), indexHash);

        repository.save(encryptedData);

      } catch (Exception e) {
        throw new RuntimeException("Failed to encrypt payload", e);
      }
    }
  }

  /**
   * Searches stored encrypted data by hashed indexes.
   *
   * <p>Returns all records whose indexHash contains all entries from the provided map. This allows
   * secure search without revealing underlying data.
   *
   * @param indexHash map of hashed attribute names and values to search for
   * @return list of matching encrypted data records
   */
  public List<EncryptedData> searchByIndex(Map<String, String> indexHash) {
    return repository.findAll().stream()
        .filter(ed -> ed.getIndexHash().entrySet().containsAll(indexHash.entrySet()))
        .toList();
  }

  /**
   * Deletes all encrypted data associated with a specific tag.
   *
   * <p>This method directly deletes documents in MongoDB without loading them into memory, making
   * it more efficient for GDPR compliance operations.
   *
   * @param tag the tag identifying the group of data to delete
   * @return the number of deleted documents
   */
  @Transactional
  public long deleteByTag(String tag) {
    log.info("Attempting to delete all data with tag: {}", tag);

    long deletedCount = repository.deleteByTag(tag);

    log.info("Successfully deleted {} document(s) with tag: {}", deletedCount, tag);
    return deletedCount;
  }
}

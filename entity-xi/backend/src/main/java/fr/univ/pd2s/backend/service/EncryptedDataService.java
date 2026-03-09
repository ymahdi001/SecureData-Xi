package fr.univ.pd2s.backend.service;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import fr.univ.pd2s.backend.common.IndexHashService;
import fr.univ.pd2s.backend.crypto.SymmetricCryptoService;
import fr.univ.pd2s.backend.crypto.SymmetricKey;
import fr.univ.pd2s.backend.mapper.EncryptionMapper;
import fr.univ.pd2s.backend.model.DepositStatistics;
import fr.univ.pd2s.backend.model.EncryptedData;
import fr.univ.pd2s.backend.model.EncryptionBatchRequest;
import fr.univ.pd2s.backend.model.EncryptionResult;
import fr.univ.pd2s.backend.repository.EncryptedDataRepository;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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
   *   <li>Generate hashed indexes from clear attributes.
   *   <li>Convert attributes to JSON.
   *   <li>Generate a new AES key.
   *   <li>Encrypt the JSON payload using AES-GCM.
   *   <li>Encrypt the AES key using RSA public key of entity R.
   *   <li>Map results to {@link EncryptedData} entity and persist.
   * </ol>
   *
   * @param request batch of payloads to encrypt and store
   * @return deposit statistics (valid count, invalid count, duration)
   */
  public DepositStatistics encryptAndStoreBatch(EncryptionBatchRequest request) {
    long startTime = System.currentTimeMillis();
    int validCount = 0;
    int invalidCount = 0;

    for (Map<String, String> attributes : request.listNonEncryptedData()) {
      try {
        Map<String, String> indexHash = indexHashService.generateCompositeIndexes(attributes);
        String payloadJson = encryptionMapper.toJson(attributes);
        SymmetricKey aesKey = symmetricCryptoService.generateKey();
        EncryptionResult aesResult = symmetricCryptoService.encrypt(payloadJson, aesKey);

        EncryptedData encryptedData =
            encryptionMapper.toEncryptedData(aesResult, request.tag(), indexHash);

        repository.save(encryptedData);
        validCount++;

      } catch (Exception e) {
        log.warn("Failed to encrypt/store payload: {}", e.getMessage());
        invalidCount++;
      }
    }

    long durationMs = System.currentTimeMillis() - startTime;
    return new DepositStatistics(validCount, invalidCount, durationMs);
  }

  /**
   * Reads a String of a JSON to extract all matching fields from a list of indexes. An index can be
   * composed of multiple sub-indexes, in which case all corresponding fields are agregated in the
   * result. If any sub-index doesn't have a corresponding field in the7 JSON entry file, the result
   * will be null.
   *
   * @param jsonString The JSON string to parse for indexes
   * @param indexes A collection of main indexes. Each main index is a collection of subindexes.
   * @return A collection of String Key/Value pairs. The key is the original index, the value is the
   *     matching field.
   */
  public Map<String, String> getIndexValuesFromJSON(
      String jsonString, Iterable<? extends Iterable<String>> indexes) {
    Map<String, String> indexesMap = new HashMap<>();

    JsonObject jsonObject = JsonParser.parseString(jsonString).getAsJsonObject();

    for (Iterable<String> mainIndex : indexes) {
      for (String subIndex : mainIndex) {
        JsonElement matchInJson = jsonObject.get(subIndex);

        if (indexesMap.containsKey(subIndex)) continue;

        if (matchInJson != null) {
          if (matchInJson.isJsonPrimitive() && matchInJson.getAsJsonPrimitive().isString()) {
            indexesMap.put(subIndex, matchInJson.getAsJsonPrimitive().getAsString());
          } else {
            indexesMap.put(subIndex, matchInJson.toString());
          }
        }
      }
    }

    return indexesMap;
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
    return repository.searchByHashedIndexes(indexHash);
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

  /**
   * Retrieves a list of all unique tags currently stored in the database. This can be useful for
   * administrative purposes, allowing users to see which tags are in use and manage them
   * accordingly.
   *
   * @return a list of unique tags
   */
  public List<String> getDistinctTags() {
    try {
      List<String> tags = repository.findDistinctTags();
      return tags != null ? tags : List.of();
    } catch (Exception e) {
      log.error("Failed to fetch distinct tags from database. Reason: {}", e.getMessage());
      return List.of();
    }
  }
}

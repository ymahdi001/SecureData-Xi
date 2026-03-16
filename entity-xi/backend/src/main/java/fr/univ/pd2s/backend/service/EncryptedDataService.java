package fr.univ.pd2s.backend.service;

import fr.univ.pd2s.backend.common.IndexHashService;
import fr.univ.pd2s.backend.crypto.SymmetricCryptoService;
import fr.univ.pd2s.backend.crypto.SymmetricKey;
import fr.univ.pd2s.backend.mapper.EncryptionMapper;
import fr.univ.pd2s.backend.model.DepositStatistics;
import fr.univ.pd2s.backend.model.EncryptedData;
import fr.univ.pd2s.backend.model.EncryptedDataResponse;
import fr.univ.pd2s.backend.model.EncryptionBatchRequest;
import fr.univ.pd2s.backend.model.EncryptionResult;
import fr.univ.pd2s.backend.repository.EncryptedDataRepository;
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
 *   <li>Encrypt tagged batches of JSON data using AES-GCM, storing them using hashed indexes for
 *       retrieval.
 *   <li>Search stored data by hashed indexes without revealing the underlying content.
 *   <li>Delete a batch of encrypted data using the tag that was used when depositing them.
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
   * @return deposit statistics (valid count, invalid count, duration)
   */
  public DepositStatistics encryptAndStoreBatch(EncryptionBatchRequest request) {
    long startTime = System.currentTimeMillis();
    int validCount = 0;
    int invalidCount = 0;

    for (Map<String, String> attributes :
        request.listNonEncryptedData().stream().distinct().toList()) {
      try {
        Map<String, String> indexHash = indexHashService.generateCompositeIndexes(attributes);
        if (indexHash.isEmpty()) continue;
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
   * Searches stored encrypted data by hashed indexes.
   *
   * <p>Returns all records whose indexHash contains all entries from the provided map. This allows
   * secure search without revealing underlying data.
   *
   * @param indexHash map of hashed attribute names and values to search for, the keys of the map
   *     must also be hashed
   * @return list of matching encrypted data records
   */
  public List<EncryptedDataResponse> searchByIndex(Map<String, String> indexHash) {
    List<EncryptedData> matches =
        repository.findAll().stream()
            .filter(ed -> ed.getIndexHash().entrySet().containsAll(indexHash.entrySet()))
            .toList();

    List<EncryptedDataResponse> response =
        matches.stream()
            .map(
                e ->
                    new EncryptedDataResponse(
                        e.getId(),
                        e.getEncryptedPayload(),
                        e.getEncryptedKs(),
                        e.getIv(),
                        e.getTag(),
                        e.getChecksum()))
            .toList();

    return response;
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

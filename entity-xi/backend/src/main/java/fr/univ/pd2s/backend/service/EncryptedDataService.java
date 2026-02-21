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
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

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
   */
  public void encryptAndStoreBatch(EncryptionBatchRequest request) {
    for (Map<String, String> attributes : request.listNonEncryptedData()) {
      try {
        Map<String, String> indexHash = indexHashService.generateCompositeIndexes(attributes);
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

  @Transactional
  public long deleteByTag(String tag) {
    log.info("Attempting to delete all data with tag: {}", tag);

    // D'abord, trouver tous les documents avec ce tag
    List<EncryptedData> docsToDelete = repository.findByTag(tag);
    log.info("Found {} documents with tag: {}", docsToDelete.size(), tag);
    
    // Ensuite, les supprimer
    if (!docsToDelete.isEmpty()) {
      repository.deleteAll(docsToDelete);
      log.info("Successfully deleted {} documents with tag: {}", docsToDelete.size(), tag);
      return docsToDelete.size();
    }
    
    log.info("No documents found with tag: {}", tag);
    return 0;
  }
}

package fr.univ.pd2s.backend.service;

import fr.univ.pd2s.backend.EncryptedDataRepository;
import fr.univ.pd2s.backend.EncryptedDataService;
import fr.univ.pd2s.backend.model.EncryptedData;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EncryptedDataServiceImpl implements EncryptedDataService {

  private static final Logger log = LoggerFactory.getLogger(EncryptedDataServiceImpl.class);

  private final EncryptedDataRepository repository;

  public EncryptedDataServiceImpl(EncryptedDataRepository repository) {
    this.repository = repository;
  }

  @Override
  public EncryptedData encryptAndStore(
      String clearPayload, Map<String, String> attributes, String tag) {
    // TODO: Implement encryption and storage logic
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  public List<EncryptedData> searchByHash(String hashKey, String hashValue) {
    // TODO: Implement search by hash logic
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  public List<EncryptedData> searchByHashes(Map<String, String> hashes) {
    // TODO: Implement search by multiple hashes logic
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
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

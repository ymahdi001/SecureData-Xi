package fr.univ.pd2s.backend.service;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import fr.univ.pd2s.backend.EncryptedDataRepository;
import fr.univ.pd2s.backend.EncryptedDataService;
import fr.univ.pd2s.backend.model.EncryptedData;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EncryptedDataServiceImpl implements EncryptedDataService {

  private static final Logger log = LoggerFactory.getLogger(EncryptedDataServiceImpl.class);

  @SuppressFBWarnings(
      value = "EI_EXPOSE_REP2",
      justification = "Spring injects repository bean; storing the reference is required for service operation")
  private final EncryptedDataRepository repository;

  public EncryptedDataServiceImpl(EncryptedDataRepository repository) {
    this.repository = Objects.requireNonNull(repository);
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
  public boolean deleteByHash(String hash) {
    log.info("Attempting to delete data with hash: {}", hash);

    Optional<EncryptedData> dataOptional = repository.findById(hash);

    if (dataOptional.isEmpty()) {
      log.warn("No data found with hash: {}", hash);
      return false;
    }

    // Suppression physique du document
    repository.deleteById(hash);
    log.info("Successfully deleted data with hash: {}", hash);

    return true;
  }
}

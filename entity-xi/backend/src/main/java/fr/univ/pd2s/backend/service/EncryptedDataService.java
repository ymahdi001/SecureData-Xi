package fr.univ.pd2s.backend.service;

import fr.univ.pd2s.backend.crypto.SymmetricCryptoService;
import fr.univ.pd2s.backend.mapper.EncryptionMapper;
import fr.univ.pd2s.backend.model.EncryptedData;
import fr.univ.pd2s.backend.model.EncryptionBatchRequest;
import fr.univ.pd2s.backend.model.EncryptionResult;
import fr.univ.pd2s.backend.repository.EncryptedDataRepository;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EncryptedDataService {
  private final SymmetricCryptoService cryptoService;
  private final EncryptionMapper encryptionMapper;
  private final EncryptedDataRepository repository;

  /**
   * Encrypts and stores a batch of payloads. Each item in the batch is a map of attributes
   * (Map<String, String>). Indexes are generated automatically by a service.
   *
   * @param request Batch request containing payloads and tag
   */
  public void encryptAndStoreBatch(EncryptionBatchRequest request) {
    // Convert each map into a json String
    List<String> payloads = encryptionMapper.toJsonList(request.listNonEncryptedData());

    // Browse each payload and encrypt it
    for (String payload : payloads) {
      try {
        // TODO remplacer par service de HashFunctionSha256Adapter
        Map<String, String> indexHash = new HashMap<>();

        // Encryption via the crypto adapter
        EncryptionResult encryptionResult = cryptoService.encrypt(payload);

        //  Map the result to EncryptedData
        EncryptedData encryptedData =
            encryptionMapper.toEncryptedData(encryptionResult, request.tag(), indexHash);

        repository.save(encryptedData);

      } catch (Exception e) { // TODO create exception handle
        throw new RuntimeException("Failed to encrypt payload:", e);
      }
    }
  }
}

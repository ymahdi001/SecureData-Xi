package fr.pd2s.backend.service;

import fr.pd2s.backend.decryption.AsymmetricDecryptService;
import fr.pd2s.backend.decryption.SymmetricDecryptService;
import fr.pd2s.backend.model.DecryptedDataResponse;
import fr.pd2s.backend.model.EncryptedDataRecord;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * Decryption service for Hub R.
 *
 * <p>Performs the hybrid decryption workflow: 1. Decrypts the AES key using RSA private key. 2.
 * Decrypts the payload JSON using AES/GCM. 3. Returns decrypted payloads along with their original
 * tags.
 */
@Service
@RequiredArgsConstructor
public class DecryptionService {

  /** AES decryption service for Hub R */
  private final SymmetricDecryptService aesService;

  /** RSA decryption service for Hub R */
  private final AsymmetricDecryptService rsaService;

  /**
   * Decrypts a list of encrypted data records from Xi nodes.
   *
   * @param encryptedDataList list of encrypted records
   * @return list of decrypted payloads with their tags
   */
  public List<DecryptedDataResponse> decrypt(List<EncryptedDataRecord> encryptedDataList) {
    return null; // TODO
  }
}

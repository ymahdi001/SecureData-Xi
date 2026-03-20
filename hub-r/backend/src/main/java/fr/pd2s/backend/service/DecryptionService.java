package fr.pd2s.backend.service;

import fr.pd2s.backend.decryption.AsymmetricDecryptService;
import fr.pd2s.backend.decryption.SymmetricDecryptService;
import fr.pd2s.backend.exception.ChecksumValidationException;
import fr.pd2s.backend.hashing.DataChecksumService;
import fr.pd2s.backend.model.DecryptedDataResponse;
import fr.pd2s.backend.model.EncryptedDataRecord;
import java.util.Base64;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Decryption service for Hub R.
 *
 * <p>Performs the hybrid decryption workflow:
 *
 * <ol>
 *   <li>Verifies data integrity using checksum validation
 *   <li>Decrypts the AES key using RSA private key
 *   <li>Decrypts the payload JSON using AES/GCM
 *   <li>Returns decrypted payloads along with their original tags
 * </ol>
 */
@Service
@RequiredArgsConstructor
public class DecryptionService {

  private static final Logger log = LoggerFactory.getLogger(DecryptionService.class);

  /** AES decryption service for Hub R */
  private final SymmetricDecryptService aesService;

  /** RSA decryption service for Hub R */
  private final AsymmetricDecryptService rsaService;

  /** Checksum service for data integrity verification */
  private final DataChecksumService checksumService;

  /**
   * Decrypts a list of encrypted data records from Xi nodes.
   *
   * @param encryptedDataList list of encrypted records
   * @return list of decrypted payloads with their tags
   */
  public List<DecryptedDataResponse> decrypt(List<EncryptedDataRecord> encryptedDataList) {
    return encryptedDataList.stream()
        .map(this::decryptRecord)
        .filter(Objects::nonNull)
        .collect(Collectors.toList());
  }

  private DecryptedDataResponse decryptRecord(EncryptedDataRecord record) {
    try {
      // Step 1: Verify data integrity using checksum
      if (record.getChecksum() != null && !record.getChecksum().isEmpty()) {
        boolean isValid =
            checksumService.verifyChecksum(record.getEncryptedPayload(), record.getChecksum());

        if (!isValid) {
          log.error(
              "Checksum validation failed for record {}. Data may have been tampered with.",
              record.getId());
          throw new ChecksumValidationException(
              "Data integrity check failed for record: " + record.getId());
        }

        log.debug("Checksum validation successful for record {}", record.getId());
      } else {
        log.warn(
            "Record {} does not have a checksum - skipping integrity verification", record.getId());
      }

      // Step 2: Decrypt the AES key using RSA
      byte[] aesKey = rsaService.decryptKey(record.getEncryptedKs());
      byte[] ivBytes = Base64.getDecoder().decode(record.getIv());

      // Step 3: Decrypt the payload using AES
      String decryptedJson = aesService.decrypt(record.getEncryptedPayload(), aesKey, ivBytes);

      return new DecryptedDataResponse(record.getTag(), record.getOrigin(), decryptedJson);

    } catch (ChecksumValidationException e) {
      log.error("Data integrity validation failed for record {}", record.getId(), e);
      return null; // Skip corrupted records
    } catch (Exception e) {
      log.error("Failed to decrypt record {}", record.getId(), e);
      return null;
    }
  }
}

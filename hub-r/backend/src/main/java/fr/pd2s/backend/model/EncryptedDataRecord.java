package fr.pd2s.backend.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Represents an encrypted data record stored in Xi nodes.
 *
 * <p>This object is received by Hub R to perform decryption. Contains AES-encrypted payload,
 * RSA-encrypted AES key, IV, tag, data origin, and index hash.
 */
@Data
@Builder
@NoArgsConstructor // Required for Jackson deserialization
@AllArgsConstructor
public class EncryptedDataRecord {

  /** Unique identifier of the record */
  private String id;

  /** Tag from the batch used for grouping */
  private String tag;

  /** The domain name or IP of the Xi the data is from */
  private String origin;

  /** AES-encrypted payload (Base64) */
  private String encryptedPayload;

  /** AES key encrypted with RSA (Base64) */
  private String encryptedKs;

  /** Initialization Vector for AES-GCM */
  private String iv;

  /** SHA-256 checksum of the encrypted payload for data integrity verification */
  private String checksum;
}

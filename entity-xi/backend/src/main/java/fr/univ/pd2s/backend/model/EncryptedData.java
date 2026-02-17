package fr.univ.pd2s.backend.model;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Represents an encrypted dataset stored in a Xi node.
 *
 * <p>Each record contains AES-encrypted payload data, the AES key encrypted with R's RSA public
 * key, an initialization vector (IV), and a set of hashed indexes to allow secure searching without
 * revealing the underlying data.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@Document(collection = "encrypted_data")
public class EncryptedData {

  /** Unique identifier for the encrypted record. */
  @Id private String id;

  /** Tag to group or identify batches of encrypted data. */
  @Indexed private String tag;

  /** Hashed indexes generated from payload attributes for secure search. */
  @Builder.Default private Map<String, String> indexHash = new HashMap<>();

  /** AES-encrypted JSON payload. */
  private String encryptedPayload;

  /** AES key encrypted with R's RSA public key. */
  private String encryptedKs;

  /** Initialization vector (IV) used for AES-GCM encryption. */
  private String iv;

  /** Timestamp of record creation. Defaults to current time. */
  private Instant createdAt = Instant.now();

  // Defensive constructor
  public EncryptedData(
      String id,
      String tag,
      Map<String, String> indexHash,
      String encryptedPayload,
      String encryptedKs,
      String iv,
      Instant createdAt) {
    this.id = id;
    this.tag = tag;
    this.indexHash = indexHash == null ? new HashMap<>() : new HashMap<>(indexHash);
    this.encryptedPayload = encryptedPayload;
    this.encryptedKs = encryptedKs;
    this.iv = iv;
    this.createdAt = createdAt;
  }

  // Defensive Getter
  public Map<String, String> getIndexHash() {
    return Map.copyOf(indexHash);
  }

  // Defensive setter
  public void setIndexHash(Map<String, String> indexHash) {
    this.indexHash = indexHash == null ? new HashMap<>() : new HashMap<>(indexHash);
  }
}

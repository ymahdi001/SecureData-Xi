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

/** Represents an encrypted dataset stored in a Xi node. */
@Getter
@Setter
@NoArgsConstructor // Requis par Spring Data MongoDB
@Document(collection = "encrypted_data")
public class EncryptedData {

  @Id private String id;

  @Indexed private String tag;

  private Map<String, String> indexHash = new HashMap<>();

  private String encryptedPayload;

  private String encryptedKs;

  private String iv;

  private String checksum;

  private Instant createdAt = Instant.now();

  /** Constructeur utilisé par le Builder et pour la logique défensive. */
  @Builder
  public EncryptedData(
      String id,
      String tag,
      Map<String, String> indexHash,
      String encryptedPayload,
      String encryptedKs,
      String iv,
      String checksum,
      Instant createdAt) {
    this.id = id;
    this.tag = tag;
    this.indexHash = (indexHash == null) ? new HashMap<>() : new HashMap<>(indexHash);
    this.encryptedPayload = encryptedPayload;
    this.encryptedKs = encryptedKs;
    this.iv = iv;
    this.checksum = checksum;
    this.createdAt = (createdAt == null) ? Instant.now() : createdAt;
  }

  // Defensive Getter : Map.copyOf retourne une map immuable
  public Map<String, String> getIndexHash() {
    return (indexHash == null) ? Map.of() : Map.copyOf(indexHash);
  }

  // Defensive setter
  public void setIndexHash(Map<String, String> indexHash) {
    this.indexHash = (indexHash == null) ? new HashMap<>() : new HashMap<>(indexHash);
  }
}

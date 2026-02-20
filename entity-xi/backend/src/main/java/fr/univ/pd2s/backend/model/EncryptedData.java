package fr.univ.pd2s.backend.model;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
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

  private Instant createdAt = Instant.now();

  /** Constructeur utilisé par le Builder et pour la logique défensive. */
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
    this.indexHash = (indexHash == null) ? new HashMap<>() : new HashMap<>(indexHash);
    this.encryptedPayload = encryptedPayload;
    this.encryptedKs = encryptedKs;
    this.iv = iv;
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

  public static EncryptedDataBuilder builder() {
    return new EncryptedDataBuilder();
  }

  public static final class EncryptedDataBuilder {
    private String id;
    private String tag;
    private Map<String, String> indexHash;
    private String encryptedPayload;
    private String encryptedKs;
    private String iv;
    private Instant createdAt;

    public EncryptedDataBuilder id(String id) {
      this.id = id;
      return this;
    }

    public EncryptedDataBuilder tag(String tag) {
      this.tag = tag;
      return this;
    }

    public EncryptedDataBuilder indexHash(Map<String, String> indexHash) {
      this.indexHash = (indexHash == null) ? new HashMap<>() : new HashMap<>(indexHash);
      return this;
    }

    public EncryptedDataBuilder encryptedPayload(String encryptedPayload) {
      this.encryptedPayload = encryptedPayload;
      return this;
    }

    public EncryptedDataBuilder encryptedKs(String encryptedKs) {
      this.encryptedKs = encryptedKs;
      return this;
    }

    public EncryptedDataBuilder iv(String iv) {
      this.iv = iv;
      return this;
    }

    public EncryptedDataBuilder createdAt(Instant createdAt) {
      this.createdAt = createdAt;
      return this;
    }

    public EncryptedData build() {
      return new EncryptedData(id, tag, indexHash, encryptedPayload, encryptedKs, iv, createdAt);
    }
  }
}

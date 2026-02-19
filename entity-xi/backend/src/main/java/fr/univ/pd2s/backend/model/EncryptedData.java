package fr.univ.pd2s.backend.model;

import java.time.Instant;
import java.util.Map;
import lombok.Getter;
import lombok.Builder;
import lombok.Setter;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Document(collection = "encrypted_data")
public class EncryptedData {
  @Id private String id;

  @Indexed private String tag;

  Map<String, String> indexHash;
  private String encryptedPayload;
  private String encryptedKs;
  private String iv; // IV for AES-GCM

  @Builder.Default private Instant createdAt = Instant.now();
}

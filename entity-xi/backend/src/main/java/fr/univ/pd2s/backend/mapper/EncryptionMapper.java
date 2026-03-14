package fr.univ.pd2s.backend.mapper;

import fr.univ.pd2s.backend.common.DataChecksumService;
import fr.univ.pd2s.backend.model.EncryptedData;
import fr.univ.pd2s.backend.model.EncryptionResult;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.internal.annotation.SuppressFBWarnings;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

/** Mapper to convert batch request DTOs into EncryptedData entities. */
@RequiredArgsConstructor
@Service
@SuppressFBWarnings("EI_EXPOSE_REP2")
// SpotBugs signals EI_EXPOSE_REP2 because ObjectMapper is mutable.
// Safe here since Spring injects a singleton and it is not modified.
public class EncryptionMapper {
  private final ObjectMapper objectMapper;
  private final DataChecksumService checksumService;

  /**
   * Convert a list of attribute maps to list of json string
   *
   * @param payloads List of maps (attributeName -> value)
   * @return List of JSON strings
   */
  public List<String> toJsonList(List<Map<String, String>> payloads) {
    return payloads.stream().map(this::toJson).collect(Collectors.toList());
  }

  /**
   * Convert a single map to json string
   *
   * @param attributes Map of attributeName -> value
   * @return JSON string
   */
  public String toJson(Map<String, String> attributes) {
    try {
      return objectMapper.writeValueAsString(attributes);
    } catch (Exception e) { // TODO create exception handle
      throw new RuntimeException("Failed to convert map to JSON", e);
    }
  }

  /**
   * Map tne encryption result to Encrypted entity
   *
   * @param result Encryption result
   * @param tag tag of provided list
   * @return EncryptedData entity ready to persist
   */
  public EncryptedData toEncryptedData(
      EncryptionResult result, String tag, Map<String, String> indexHash) {

    // Calculate checksum of the encrypted payload for data integrity verification
    String checksum = checksumService.calculateChecksum(result.encryptedPayload());

    return EncryptedData.builder()
        .indexHash(indexHash)
        .tag(tag)
        .createdAt(Instant.now())
        .encryptedKs(result.encryptedKs())
        .encryptedPayload(result.encryptedPayload())
        .iv(result.iv())
        .checksum(checksum)
        .build();
  }
}

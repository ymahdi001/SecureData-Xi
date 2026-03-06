package fr.pd2s.backend.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import fr.pd2s.backend.model.DecryptedDataResponse;
import fr.pd2s.backend.model.EncryptedDataRecord;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ClassPathResource;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
public class DecryptionServiceFileTest {

  @Autowired private DecryptionService decryptionService;

  private ObjectMapper objectMapper;

  @BeforeEach
  void setUp() {
    objectMapper = new ObjectMapper();
    objectMapper.registerModule(new JavaTimeModule());
  }

  @Test
  void shouldDecryptJsonFile() throws Exception {
    System.out.println("-----------------------------------\n");
    ClassPathResource resource = new ClassPathResource("encryption.json");
    JsonNode root = objectMapper.readTree(resource.getInputStream());

    EncryptedDataRecord record =
        EncryptedDataRecord.builder()
            .id(root.path("id").path("$oid").asText())
            .tag(root.path("tag").asText())
            .encryptedPayload(root.path("encryptedPayload").asText())
            .encryptedKs(root.path("encryptedKs").asText())
            .iv(root.path("iv").asText())
            .createdAt(Instant.parse(root.path("createdAt").path("$date").asText()))
            .build();
    List<DecryptedDataResponse> results = decryptionService.decrypt(List.of(record));

    assertNotNull(results);
    assertEquals(1, results.size());

    DecryptedDataResponse response = results.get(0);
    assertEquals("list-2026-01", response.tag());

    System.out.println("Payload successfully decrypted!");
    System.out.println("Content : " + response.payloadJson());
    System.out.println("\n-----------------------------------");
  }

  @Test
  void shouldDecryptJsonFileWithMultipleRecords() throws Exception {
    ClassPathResource resource = new ClassPathResource("encryption.json");
    JsonNode root = objectMapper.readTree(resource.getInputStream());

    EncryptedDataRecord record1 =
        EncryptedDataRecord.builder()
            .id(root.path("id").path("$oid").asText())
            .tag(root.path("tag").asText())
            .encryptedPayload(root.path("encryptedPayload").asText())
            .encryptedKs(root.path("encryptedKs").asText())
            .iv(root.path("iv").asText())
            .createdAt(Instant.parse(root.path("createdAt").path("$date").asText()))
            .build();

    EncryptedDataRecord record2 =
        EncryptedDataRecord.builder()
            .id("fake-id-2")
            .tag("tag-2")
            .encryptedPayload(record1.getEncryptedPayload())
            .encryptedKs(record1.getEncryptedKs())
            .iv(record1.getIv())
            .createdAt(Instant.now())
            .build();

    List<DecryptedDataResponse> results = decryptionService.decrypt(List.of(record1, record2));

    assertNotNull(results);
    assertEquals(2, results.size(), "The service must have decrypted both records");
    assertEquals("list-2026-01", results.get(0).tag());
    assertEquals("tag-2", results.get(1).tag());
  }

  @Test
  void shouldHandleMalformedJsonFile() {
    String malformedJsonContent = "{ id: \"missing-quotes, tag: }";

    assertNotNull(
        assertThrows(
            Exception.class,
            () -> {
              objectMapper.readTree(malformedJsonContent);
            },
            "Jackson must reject malformed JSON before even sending it to the service"));
  }

  @Test
  void shouldHandleEmptyJsonArray() {
    List<EncryptedDataRecord> emptyList = List.of();

    List<DecryptedDataResponse> results = decryptionService.decrypt(emptyList);

    assertNotNull(results);
    assertTrue(results.isEmpty(), "Deciphering an empty list should return an empty list");
  }
}

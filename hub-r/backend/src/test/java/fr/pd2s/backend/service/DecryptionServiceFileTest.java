package fr.pd2s.backend.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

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

@SpringBootTest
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
}

package fr.univ.pd2s.backend.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import fr.univ.pd2s.backend.model.EncryptedData;
import fr.univ.pd2s.backend.model.EncryptionBatchRequest;
import fr.univ.pd2s.backend.repository.EncryptedDataRepository;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
public class EncryptedDataE2ETest {
  @Autowired private MockMvc mockMvc;

  @Autowired private ObjectMapper objectMapper;

  @Autowired private EncryptedDataRepository repository;

  @BeforeEach
  void setUp() {
    repository.deleteAll();
  }

  @Test
  void test_Deposit_ShouldPersistInRealDatabase() throws Exception {
    // Given
    String sensitiveData = "This is a sensitive Data";
    Map<String, String> attributes =
        Map.of(
            "firstname", "test",
            "lastname", "tester",
            "email", "test@example.com",
            "rib", sensitiveData);
    EncryptionBatchRequest request = new EncryptionBatchRequest(List.of(attributes), "TAG1");
    String requestJson = objectMapper.writeValueAsString(request);
    mockMvc
        .perform(post("/api/deposit").contentType("application/json").content(requestJson))
        .andExpect(status().isAccepted());

    List<EncryptedData> data = repository.findAll();
    assertThat(data).hasSize(1);

    EncryptedData encryptedData = data.get(0);
    assertThat(encryptedData.getTag()).isEqualTo("TAG1");
    assertThat(encryptedData.getEncryptedPayload()).isNotBlank();
    assertThat(encryptedData.getEncryptedKs()).isNotBlank();
    assertThat(encryptedData.getIv()).isNotBlank();
    // assertThat(encryptedData.getIndexHash()).isNotEmpty();  Not Implemented yet
    assertThat(encryptedData.getEncryptedPayload()).doesNotContain(sensitiveData);
    encryptedData
        .getIndexHash()
        .values()
        .forEach(
            index -> {
              assertThat(index).doesNotContain(sensitiveData);
            });
  }

  @Test
  @Tag("performance")
  @EnabledIfSystemProperty(named = "runPerf", matches = "true")
  void test_Performance_E2E_250KData() throws Exception {
    int dataSize = 250_000;

    List<Map<String, String>> data =
        IntStream.range(0, dataSize)
            .mapToObj(
                i ->
                    Map.of(
                        "firstname", "test" + i,
                        "lastname", "tester" + i,
                        "email", "test" + i + "@example.com"))
            .toList();

    EncryptionBatchRequest request = new EncryptionBatchRequest(data, "PERF-TAG");

    long startTime = System.currentTimeMillis();

    mockMvc
        .perform(
            post("/api/deposit")
                .contentType("application/json")
                .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isAccepted());

    long count = repository.count();
    assertThat(count).isEqualTo(dataSize);
    long endTime = System.currentTimeMillis();
    System.out.println(
        "Time taken to process " + dataSize + " records: " + (endTime - startTime) + " ms");
  }
}

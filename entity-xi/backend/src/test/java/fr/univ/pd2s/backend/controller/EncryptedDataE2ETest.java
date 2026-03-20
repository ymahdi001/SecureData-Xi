package fr.univ.pd2s.backend.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import fr.univ.pd2s.backend.common.IndexHashService;
import fr.univ.pd2s.backend.model.EncryptedData;
import fr.univ.pd2s.backend.model.EncryptionBatchRequest;
import fr.univ.pd2s.backend.repository.EncryptedDataRepository;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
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
  @WithMockUser(
      username = "user",
      roles = {"USER"})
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
    assertThat(encryptedData.getIndexHash()).isNotEmpty();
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
  @WithMockUser(
      username = "user",
      roles = {"USER"})
  void test_DeleteDataByTag_ShouldDeleteDataAndReturnConfirmation() throws Exception {
    String tagToDelete = "TAG-DELETE";
    Map<String, String> attributes =
        Map.of(
            "firstname", "test",
            "lastname", "tester",
            "email", "test@example.com");
    EncryptionBatchRequest request = new EncryptionBatchRequest(List.of(attributes), tagToDelete);
    String requestJson = objectMapper.writeValueAsString(request);
    mockMvc
        .perform(post("/api/deposit").contentType("application/json").content(requestJson))
        .andExpect(status().isAccepted());

    long countBeforeDelete = repository.count();
    assertThat(countBeforeDelete).isEqualTo(1);

    mockMvc
        .perform(delete("/api/data/{tag}", tagToDelete))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.deleted").value(true))
        .andExpect(jsonPath("$.message").exists());

    long countAfterDelete = repository.count();
    assertThat(countAfterDelete).isEqualTo(0);
  }

  @Test
  @WithMockUser(
      username = "user",
      roles = {"USER"})
  void test_DeleteDataByTag_ShouldReturnNotFound_WhenTagDoesNotExist() throws Exception {
    String nonExistentTag = "NON-EXISTENT-TAG";
    mockMvc
        .perform(delete("/api/data/{tag}", nonExistentTag))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.deleted").value(false))
        .andExpect(jsonPath("$.message").exists());
  }

  @Test
  @WithMockUser(
      username = "user",
      roles = {"USER"})
  void test_DeleteDataByTag_ShouldDeleteOnlyDataWithSpecifiedTag() throws Exception {
    String tagToDelete = "TAG-DELETE";
    String otherTag = "TAG-OTHER";
    Map<String, String> attributes1 =
        Map.of(
            "firstname", "test1",
            "lastname", "tester1",
            "email", "test1@example.com");
    Map<String, String> attributes2 =
        Map.of(
            "firstname", "test2",
            "lastname", "tester2",
            "email", "test2@example.com");
    EncryptionBatchRequest request1 = new EncryptionBatchRequest(List.of(attributes1), tagToDelete);
    EncryptionBatchRequest request2 = new EncryptionBatchRequest(List.of(attributes2), otherTag);
    String requestJson1 = objectMapper.writeValueAsString(request1);
    String requestJson2 = objectMapper.writeValueAsString(request2);
    mockMvc
        .perform(post("/api/deposit").contentType("application/json").content(requestJson1))
        .andExpect(status().isAccepted());
    mockMvc
        .perform(post("/api/deposit").contentType("application/json").content(requestJson2))
        .andExpect(status().isAccepted());
    long countBeforeDelete = repository.count();
    assertThat(countBeforeDelete).isEqualTo(2);

    mockMvc
        .perform(delete("/api/data/{tag}", tagToDelete))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.deleted").value(true))
        .andExpect(jsonPath("$.message").exists());
    long countAfterDelete = repository.count();
    assertThat(countAfterDelete).isEqualTo(1);
    List<EncryptedData> remainingData = repository.findAll();
    assertThat(remainingData).hasSize(1);
    assertThat(remainingData.get(0).getTag()).isEqualTo(otherTag);
  }

  @Test
  @WithMockUser(
      username = "user",
      roles = {"USER"})
  void test_Fetch_ShouldNotReturnPlaintextSensitiveContent() throws Exception {
    String sensitiveData = "RIB-SECRET-123456789";
    Map<String, String> attributes =
        Map.of(
            "firstname", "alice",
            "lastname", "doe",
            "email", "alice@example.com",
            "rib", sensitiveData);

    EncryptionBatchRequest request = new EncryptionBatchRequest(List.of(attributes), "TAG-FETCH");

    mockMvc
        .perform(
            post("/api/deposit")
                .contentType("application/json")
                .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isAccepted());

    List<EncryptedData> storedData = repository.findAll();
    assertThat(storedData).hasSize(1);

    Map<String, String> hashedIndexes = storedData.get(0).getIndexHash();

    MvcResult fetchResult =
        mockMvc
            .perform(
                post("/api/fetch")
                    .contentType("application/json")
                    .content(objectMapper.writeValueAsString(hashedIndexes)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$.length()").value(1))
            .andReturn();

    String responseJson = fetchResult.getResponse().getContentAsString();
    assertThat(responseJson).doesNotContain(sensitiveData);
  }

  @Test
  @WithMockUser(
      username = "user",
      roles = {"USER"})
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

  @Nested
  class DistinctTagsTests {
    @Test
    @WithMockUser(
        username = "user",
        roles = {"USER"})
    void testGetDistinctTags_ShouldReturnUniqueTags() throws Exception {
      String tag1 = "TAG1";
      String tag2 = "TAG2";
      Map<String, String> attributes1 =
          Map.of(
              "firstname", "test1",
              "lastname", "tester1",
              "email", "test1@example.com");
      Map<String, String> attributes2 =
          Map.of(
              "firstname", "test2",
              "lastname", "tester2",
              "email", "test2@example.com");
      EncryptionBatchRequest request1 = new EncryptionBatchRequest(List.of(attributes1), tag1);
      EncryptionBatchRequest request2 = new EncryptionBatchRequest(List.of(attributes2), tag2);
      String requestJson1 = objectMapper.writeValueAsString(request1);
      String requestJson2 = objectMapper.writeValueAsString(request2);
      mockMvc
          .perform(post("/api/deposit").contentType("application/json").content(requestJson1))
          .andExpect(status().isAccepted());
      mockMvc
          .perform(post("/api/deposit").contentType("application/json").content(requestJson2))
          .andExpect(status().isAccepted());

      mockMvc
          .perform(get("/api/tags").contentType("application/json"))
          .andExpect(status().isOk())
          .andExpect(jsonPath("$").isArray())
          .andExpect(jsonPath("$[?(@ == '" + tag1 + "')]").exists())
          .andExpect(jsonPath("$[?(@ == '" + tag2 + "')]").exists());
    }

    @Test
    @WithMockUser(
        username = "user",
        roles = {"USER"})
    void testGetDistinctTags_ShouldReturnEmptyList_WhenNoData() throws Exception {
      mockMvc
          .perform(get("/api/tags").contentType("application/json"))
          .andExpect(status().isOk())
          .andExpect(jsonPath("$").isArray())
          .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void testGetDistinctTags_ShouldBeAuthenticated() throws Exception {
      mockMvc
          .perform(get("/api/tags").contentType("application/json"))
          .andExpect(status().isUnauthorized());
    }
  }

  @Nested
  class FetchIndexTests {

    @Autowired private IndexHashService hashIndexService;

    @Test
    @WithMockUser(
        username = "user",
        roles = {"USER"})
    void testFetchByMultipleHashes_ShouldReturnMatchingRecords() throws Exception {
      String tag = "TAG-FETCH";
      Map<String, String> attributes =
          Map.of(
              "firstname", "test",
              "lastname", "tester",
              "email", "test@example.com");
      EncryptionBatchRequest request = new EncryptionBatchRequest(List.of(attributes), tag);
      String requestJson = objectMapper.writeValueAsString(request);
      mockMvc
          .perform(post("/api/deposit").contentType("application/json").content(requestJson))
          .andExpect(status().isAccepted());

      Map<String, String> indexHashes = hashIndexService.generateCompositeIndexes(attributes);
      mockMvc
          .perform(
              post("/api/fetch")
                  .contentType("application/json")
                  .content(objectMapper.writeValueAsString(indexHashes)))
          .andExpect(status().isOk())
          .andExpect(jsonPath("$").isArray())
          .andExpect(jsonPath("$[0].encryptedPayload").exists())
          .andExpect(jsonPath("$[0].encryptedKs").exists())
          .andExpect(jsonPath("$[0].iv").exists())
          .andExpect(jsonPath("$[0].tag").value(tag));
    }

    @Test
    @WithMockUser(
        username = "user",
        roles = {"USER"})
    void testFetchByMultipleHashes_ShouldReturnEmptyList_WhenNoMatch() throws Exception {
      Map<String, String> indexHashes = Map.of("firstname", "nonexistenthash");
      mockMvc
          .perform(
              post("/api/fetch")
                  .contentType("application/json")
                  .content(objectMapper.writeValueAsString(indexHashes)))
          .andExpect(status().isOk())
          .andExpect(jsonPath("$").isArray())
          .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void testFetchByMultipleHashes_DontNeedToBeAuthenticated() throws Exception {
      Map<String, String> indexHashes = Map.of("firstname", "anyhash");
      mockMvc
          .perform(
              post("/api/fetch")
                  .contentType("application/json")
                  .content(objectMapper.writeValueAsString(indexHashes)))
          .andExpect(status().isOk());
    }
  }
}

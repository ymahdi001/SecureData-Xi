package fr.univ.pd2s.backend.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import fr.univ.pd2s.backend.model.AuthenticationResponse;
import fr.univ.pd2s.backend.model.EncryptedData;
import fr.univ.pd2s.backend.model.EncryptionBatchRequest;
import fr.univ.pd2s.backend.service.EncryptedDataService;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
class EncryptedDataControllerTest {
  private static final String AUTH_HEADER = "Authorization";
  private static final String CONTENT_TYPE_JSON = "application/json";
  private static final String DEPOSIT_URL = "/deposit";
  private static final String DATA_URL = "/data";
  private String token;
  @Autowired private MockMvc mockMvc;

  @MockitoBean private EncryptedDataService encryptionService;

  @Autowired private ObjectMapper objectMapper;

  @BeforeEach
  void setUp() throws Exception {
    // Obtain the token only once before each test
    MvcResult loginResult =
        mockMvc
            .perform(
                post("/auth/login")
                    .contentType("application/json")
                    .content("{\"username\":\"admin@example.com\",\"password\":\"adminpass\"}"))
            .andExpect(status().isOk())
            .andReturn();

    token =
        objectMapper
            .readValue(loginResult.getResponse().getContentAsString(), AuthenticationResponse.class)
            .token();
  }

  @Test
  void testEncryptBatchWithValidData() throws Exception {
    EncryptionBatchRequest request =
        new EncryptionBatchRequest(
            List.of(
                Map.of(
                    "firstname", "test",
                    "lastname", "tester",
                    "email", "test.tester@example.com")),
            "TAG1");

    mockMvc
        .perform(
            post(DEPOSIT_URL)
                .header(AUTH_HEADER, "Bearer " + token)
                .contentType(CONTENT_TYPE_JSON)
                .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isAccepted());
  }

  @Test
  void testEncryptBatchWithRealRequest() throws Exception {
    EncryptionBatchRequest request =
        new EncryptionBatchRequest(
            List.of(
                Map.of(
                    "firstname", "test",
                    "lastname", "tester",
                    "email", "test.tester@example.com")),
            "TAG1");

    String requestJson = objectMapper.writeValueAsString(request);

    mockMvc
        .perform(
            post(DEPOSIT_URL)
                .header(AUTH_HEADER, "Bearer " + token)
                .contentType(CONTENT_TYPE_JSON)
                .content(requestJson))
        .andExpect(status().isAccepted());

    verify(encryptionService).encryptAndStoreBatch(any(EncryptionBatchRequest.class));
  }

  @Test
  void testEncryptBatchWithNoData() throws Exception {
    EncryptionBatchRequest request = new EncryptionBatchRequest(List.of(), "TAG1");
    String requestJson = objectMapper.writeValueAsString(request);

    mockMvc
        .perform(
            post(DEPOSIT_URL)
                .header(AUTH_HEADER, "Bearer " + token)
                .contentType(CONTENT_TYPE_JSON)
                .content(requestJson))
        .andExpect(status().isBadRequest());

    verify(encryptionService, never()).encryptAndStoreBatch(any(EncryptionBatchRequest.class));
  }

  @Test
  void testEncryptBatchWithAnEmptyData() throws Exception {
    EncryptionBatchRequest request = new EncryptionBatchRequest(List.of(Map.of()), "TAG1");

    String requestJson = objectMapper.writeValueAsString(request);

    mockMvc
        .perform(
            post(DEPOSIT_URL)
                .header(AUTH_HEADER, "Bearer " + token)
                .contentType(CONTENT_TYPE_JSON)
                .content(requestJson))
        .andExpect(status().isBadRequest());

    verify(encryptionService, never()).encryptAndStoreBatch(any(EncryptionBatchRequest.class));
  }

  @Test
  void testEncryptBatchWithMissingTag() throws Exception {
    EncryptionBatchRequest request =
        new EncryptionBatchRequest(
            List.of(
                Map.of(
                    "firstname", "test",
                    "lastname", "tester",
                    "email", "test.tester@example.com")),
            null);
    String requestJson = objectMapper.writeValueAsString(request);

    mockMvc
        .perform(
            post(DEPOSIT_URL)
                .header(AUTH_HEADER, "Bearer " + token)
                .contentType(CONTENT_TYPE_JSON)
                .content(requestJson))
        .andExpect(status().isBadRequest());

    verify(encryptionService, never()).encryptAndStoreBatch(any(EncryptionBatchRequest.class));
  }

  @Test
  void testEncryptBatchWithBlankInformation() throws Exception {
    EncryptionBatchRequest request =
        new EncryptionBatchRequest(
            List.of(
                Map.of(
                    "", "",
                    "lastname", "tester")),
            "TAG1");
    String requestJson = objectMapper.writeValueAsString(request);
    mockMvc
        .perform(
            post(DEPOSIT_URL)
                .header(AUTH_HEADER, "Bearer " + token)
                .contentType(CONTENT_TYPE_JSON)
                .content(requestJson))
        .andExpect(status().isBadRequest());
    verify(encryptionService, never()).encryptAndStoreBatch(any(EncryptionBatchRequest.class));
  }

  @Test
  void testDeleteDataByTag_ShouldReturnOk_WhenTagExists() throws Exception {
    String tagToDelete = "TAG1";
    long deletedCount = 3;

    when(encryptionService.deleteByTag(tagToDelete)).thenReturn(deletedCount);

    mockMvc
        .perform(delete(DATA_URL + "/{tag}", tagToDelete).header(AUTH_HEADER, "Bearer " + token))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.deleted").value(true))
        .andExpect(jsonPath("$.message").exists());

    verify(encryptionService).deleteByTag(tagToDelete);
  }

  @Test
  void testDeleteDatabyTag_ShouldReturnNotFound_WhenTagDoesNotExist() throws Exception {
    String tagToDelete = "NOTAG";

    when(encryptionService.deleteByTag(tagToDelete)).thenReturn(0L);

    mockMvc
        .perform(delete(DATA_URL + "/{tag}", tagToDelete).header(AUTH_HEADER, "Bearer " + token))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.deleted").value(false))
        .andExpect(jsonPath("$.message").exists());

    verify(encryptionService).deleteByTag(tagToDelete);
  }

  @Test
  void testDeleteDataByTag_ShouldReturnBadRequest_WhenTagIsBlank() throws Exception {
    String blankTag = "   ";
    mockMvc
        .perform(delete(DATA_URL + "/{tag}", blankTag).header(AUTH_HEADER, "Bearer " + token))
        .andExpect(status().isBadRequest());
    verify(encryptionService, never()).deleteByTag(any(String.class));
  }

  @Test
  void testFetchByMultipleHashes_ShouldReturnRecords_WhenHashesMatch() throws Exception {
    Map<String, String> indexHashes =
        Map.of(
            "firstname", "hashed-firstname-123",
            "lastname", "hashed-lastname-456");

    EncryptedData mockRecord =
        EncryptedData.builder()
            .id("1")
            .tag("tag1")
            .encryptedPayload("encrypted-payload-xyz")
            .build();

    when(encryptionService.searchByIndex(indexHashes)).thenReturn(List.of(mockRecord));

    String requestJson = objectMapper.writeValueAsString(indexHashes);

    mockMvc
        .perform(post("/api/fetch").contentType("application/json").content(requestJson))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$").isArray())
        .andExpect(jsonPath("$.length()").value(1))
        .andExpect(jsonPath("$[0].id").value("1"))
        .andExpect(jsonPath("$[0].tag").value("tag1"));

    verify(encryptionService).searchByIndex(indexHashes);
  }

  @Test
  void testFetchByMultipleHashes_ShouldReturnEmptyList_WhenNoMatchFound() throws Exception {
    Map<String, String> unknownHashes = Map.of("email", "unknown-hash-789");

    when(encryptionService.searchByIndex(unknownHashes)).thenReturn(List.of());

    String requestJson = objectMapper.writeValueAsString(unknownHashes);

    mockMvc
        .perform(post("/api/fetch").contentType("application/json").content(requestJson))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$").isArray())
        .andExpect(jsonPath("$.length()").value(0));

    verify(encryptionService).searchByIndex(unknownHashes);
  }

  @Test
  void testFetchByMultipleHashes_ShouldReturnBadRequest_WhenBodyIsMissing() throws Exception {
    mockMvc
        .perform(post("/api/fetch").contentType("application/json"))
        .andExpect(status().isBadRequest());

    verify(encryptionService, never()).searchByIndex(any());
  }

  @Test
  void testFetchByMultipleHashes_ShouldReturnBadRequest_WhenHashesMapIsEmpty() throws Exception {
    Map<String, String> emptyHashes = Map.of();
    String requestJson = objectMapper.writeValueAsString(emptyHashes);

    mockMvc
        .perform(post("/api/fetch").contentType("application/json").content(requestJson))
        .andExpect(status().isBadRequest());

    verify(encryptionService, never()).searchByIndex(any());
  }
}

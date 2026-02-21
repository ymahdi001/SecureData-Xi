package fr.univ.pd2s.backend.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import fr.univ.pd2s.backend.model.EncryptionBatchRequest;
import fr.univ.pd2s.backend.service.EncryptedDataService;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

@WebMvcTest(EncryptedDataController.class)
@AutoConfigureMockMvc(addFilters = false)
class EncryptedDataControllerTest {
  @Autowired private MockMvc mockMvc;

  @MockitoBean private EncryptedDataService encryptionService;

  @Autowired private ObjectMapper objectMapper;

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
        .perform(post("/api/deposit").contentType("application/json").content(requestJson))
        .andExpect(status().isAccepted());

    verify(encryptionService).encryptAndStoreBatch(any(EncryptionBatchRequest.class));
  }

  @Test
  void testEncryptBatchWithNoData() throws Exception {
    EncryptionBatchRequest request = new EncryptionBatchRequest(List.of(), "TAG1");
    String requestJson = objectMapper.writeValueAsString(request);

    mockMvc
        .perform(post("/api/deposit").contentType("application/json").content(requestJson))
        .andExpect(status().isBadRequest());

    verify(encryptionService, never()).encryptAndStoreBatch(any(EncryptionBatchRequest.class));
  }

  @Test
  void testEncryptBatchWithAnEmptyData() throws Exception {
    EncryptionBatchRequest request = new EncryptionBatchRequest(List.of(Map.of()), "TAG1");

    String requestJson = objectMapper.writeValueAsString(request);

    mockMvc
        .perform(post("/api/deposit").contentType("application/json").content(requestJson))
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
        .perform(post("/api/deposit").contentType("application/json").content(requestJson))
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
        .perform(post("/api/deposit").contentType("application/json").content(requestJson))
        .andExpect(status().isBadRequest());
    verify(encryptionService, never()).encryptAndStoreBatch(any(EncryptionBatchRequest.class));
  }
}

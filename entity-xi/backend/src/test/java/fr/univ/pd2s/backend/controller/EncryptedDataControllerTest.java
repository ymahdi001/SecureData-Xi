package fr.univ.pd2s.backend.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import fr.univ.pd2s.backend.model.EncryptionBatchRequest;
import fr.univ.pd2s.backend.service.EncryptedDataService;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;

class EncryptedDataControllerTest {
  @Autowired private MockMvc mockMvc;

  private EncryptedDataService service;
  private EncryptedDataController controller;

  @BeforeEach
  void setUp() {
    service = mock(EncryptedDataService.class);
    controller = new EncryptedDataController(service);
  }

  @Test
  void testEncryptBatchWithRealRequest() {
    EncryptionBatchRequest request =
        new EncryptionBatchRequest(List.of(Map.of("key1", "value1")), "TAG1");

    ResponseEntity<Void> response = controller.encryptBatch(request);

    assertEquals(HttpStatus.ACCEPTED, response.getStatusCode());
    verify(service).encryptAndStoreBatch(request);
  }
}

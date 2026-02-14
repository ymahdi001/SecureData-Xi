package fr.univ.pd2s.backend.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import fr.univ.pd2s.backend.model.EncryptionBatchRequest;
import fr.univ.pd2s.backend.service.EncryptedDataService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

class EncryptedDataControllerTest {

  private EncryptedDataService service;
  private EncryptedDataController controller;

  @BeforeEach
  void setUp() {
    service = mock(EncryptedDataService.class);
    controller = new EncryptedDataController(service);
  }

  @Test
  void testEncryptBatch() {
    EncryptionBatchRequest request = mock(EncryptionBatchRequest.class);

    ResponseEntity<Void> response = controller.encryptBatch(request);

    assertEquals(HttpStatus.ACCEPTED, response.getStatusCode());
    verify(service).encryptAndStoreBatch(request);
  }
}

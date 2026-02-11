package fr.univ.pd2s.backend.controller;

import fr.univ.pd2s.backend.model.EncryptionBatchRequest;
import fr.univ.pd2s.backend.service.EncryptedDataService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/encryption") // TODO à modifier
public class EncryptedDataController {

  private final EncryptedDataService encryptionService;

  @PostMapping("/batch") // TODO à modifier
  public ResponseEntity<Void> encryptBatch(@RequestBody EncryptionBatchRequest request) {
    encryptionService.encryptAndStoreBatch(request);
    return ResponseEntity.status(HttpStatus.ACCEPTED).build();
  }
}

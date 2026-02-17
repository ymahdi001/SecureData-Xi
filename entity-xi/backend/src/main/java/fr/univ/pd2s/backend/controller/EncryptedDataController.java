package fr.univ.pd2s.backend.controller;

import fr.univ.pd2s.backend.model.EncryptionBatchRequest;
import fr.univ.pd2s.backend.service.EncryptedDataService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for handling encryption requests.
 *
 * <p>Provides endpoints to encrypt and store batches of JSON payloads in the distributed storage
 * nodes (Xi) using the hybrid encryption workflow (AES + RSA).
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/encryption") // TODO: adjust path if needed
public class EncryptedDataController {

  /** Service responsible for encrypting and storing data. */
  private final EncryptedDataService encryptionService;

  /**
   * Encrypts a batch of payloads and stores them securely.
   *
   * <p>Receives a batch of JSON payloads via {@link EncryptionBatchRequest}, encrypts each payload
   * with AES, encrypts the AES key with RSA, generates hashed indexes, and stores the results in Xi
   * nodes.
   *
   * @param request the batch of payloads to encrypt
   * @return HTTP 202 Accepted if the batch is successfully received for processing
   */
  @PostMapping("/batch") // TODO: adjust endpoint path if needed
  public ResponseEntity<Void> encryptBatch(@Valid @RequestBody EncryptionBatchRequest request) {
    encryptionService.encryptAndStoreBatch(request);
    return ResponseEntity.status(HttpStatus.ACCEPTED).build();
  }
}

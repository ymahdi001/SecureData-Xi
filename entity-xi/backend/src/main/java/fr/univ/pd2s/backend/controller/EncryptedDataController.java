package fr.univ.pd2s.backend.controller;

import fr.univ.pd2s.backend.audit.AuditLogger;
import fr.univ.pd2s.backend.config.ApiEndoints;
import fr.univ.pd2s.backend.model.DeletionResponse;
import fr.univ.pd2s.backend.model.DepositStatistics;
import fr.univ.pd2s.backend.model.EncryptedDataResponse;
import fr.univ.pd2s.backend.model.EncryptionBatchRequest;
import fr.univ.pd2s.backend.service.EncryptedDataService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.internal.annotation.SuppressFBWarnings;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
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
@RequestMapping(ApiEndoints.API_BASE)
@Tag(
    name = "Encrypted Data Management",
    description = "Endpoints to encrypt, store, fetch, and delete encrypted data records")
@SuppressFBWarnings("EI_EXPOSE_REP2")
public class EncryptedDataController {

  /** Service responsible for encrypting and storing data. */
  private final EncryptedDataService encryptionService;

  private final AuditLogger auditLogger;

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
  @PostMapping(ApiEndoints.DEPOSIT)
  public ResponseEntity<Void> encryptBatch(
      @Valid @RequestBody EncryptionBatchRequest request, Authentication auth) {
    DepositStatistics stats = encryptionService.encryptAndStoreBatch(request);
    auditLogger.logDeposit(
        resolveUsername(auth),
        request.tag(),
        stats.validCount(),
        stats.invalidCount(),
        stats.durationMs());
    return ResponseEntity.status(HttpStatus.ACCEPTED).build();
  }

  /**
   * DELETE /data/{tag} - Supprime définitivement toutes les données associées à un tag. Endpoint
   * RGPD pour la suppression physique des données par tag.
   *
   * @param tag Le tag identifiant le groupe de données à supprimer
   * @return Réponse de confirmation de suppression
   */
  @DeleteMapping(ApiEndoints.DELETE_BY_TAG)
  public ResponseEntity<DeletionResponse> deleteDataByTag(
      @PathVariable @NotBlank String tag, Authentication auth) {
    long deletedCount = encryptionService.deleteByTag(tag);
    auditLogger.logDeletion(resolveUsername(auth), tag, deletedCount);

    if (deletedCount > 0) {
      DeletionResponse response =
          DeletionResponse.builder()
              .deleted(true)
              .message(
                  String.format(
                      "Successfully deleted %d data entries with tag: %s", deletedCount, tag))
              .build();
      return ResponseEntity.ok(response);
    } else {
      DeletionResponse response =
          DeletionResponse.builder()
              .deleted(false)
              .message("No data found with the specified tag")
              .build();
      return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }
  }

  /**
   * Fetches encrypted documents based on multiple hashed criteria.
   *
   * <p>Receives a map of hashed indexes from the Hub-R node and returns the corresponding encrypted
   * records from the local storage.
   *
   * @param indexHashes map of hashed indexes to search for
   * @return list of matching encrypted data records
   */
  @PostMapping(ApiEndoints.FETCH)
  public ResponseEntity<List<EncryptedDataResponse>> fetchByMultipleHashes(
      @RequestBody Map<String, String> indexHashes, HttpServletRequest httpRequest) {
    if (indexHashes == null || indexHashes.isEmpty()) {
      return ResponseEntity.badRequest().build();
    }

    auditLogger.logFetch(httpRequest.getRemoteAddr(), httpRequest.getRequestURI(), indexHashes);
    List<EncryptedDataResponse> foundRecords = encryptionService.searchByIndex(indexHashes);
    return ResponseEntity.ok(foundRecords);
  }

  /**
   * GET /tags - Fetches distinct tags from the stored encrypted data. Endpoint for retrieving all
   * unique tags stored.
   *
   * @return List of distinct tags or a message if no tags are found
   */
  @GetMapping(ApiEndoints.GET_TAGS)
  public ResponseEntity<List<String>> getDistinctTags() {
    List<String> tags = encryptionService.getDistinctTags();
    return ResponseEntity.ok(tags);
  }

  private static String resolveUsername(Authentication auth) {
    return (auth != null && auth.isAuthenticated()) ? auth.getName() : "anonymous";
  }
}

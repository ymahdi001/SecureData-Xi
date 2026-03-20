package fr.pd2s.backend.controller;

import fr.pd2s.backend.audit.AuditLogger;
import fr.pd2s.backend.config.ApiEndpoints;
import fr.pd2s.backend.hashing.IndexHashService;
import fr.pd2s.backend.model.DecryptedDataResponse;
import fr.pd2s.backend.model.EncryptedDataRecord;
import fr.pd2s.backend.service.BroadcastService;
import fr.pd2s.backend.service.DecryptionService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/**
 * Hub R REST controller.
 *
 * <p>Receives search requests from the client as clear-text query attributes, computes composite
 * hashed indexes locally (T13.1), queries Xi nodes with only those hashes (T13.2), decrypts the
 * retrieved payloads, and returns the decrypted JSON responses.
 */
@RestController
@RequiredArgsConstructor
@Tag(
    name = "Hub R Decryption",
    description =
        "Endpoints for searching encrypted data via Hub R and returning decrypted responses")
public class HubRController {

  /** Service to decrypt AES keys and payloads */
  private final DecryptionService decryptionService;

  /** Service to compute composite hashed indexes from clear-text query attributes */
  private final IndexHashService indexHashService;

  /** Service to broadcast to all xi */
  private final BroadcastService broadcastService;

  /** Service to log search and deposit operations for auditing purposes */
  private final AuditLogger auditLogger;

  /**
   * Searches encrypted data stored on Xi nodes.
   *
   * <p>The client sends plain-text query attributes (e.g. {@code {firstname: "John", lastname:
   * "Doe"}}). Hub R computes the corresponding hashed indexes locally and forwards <em>only</em>
   * the hashes to Xi nodes, ensuring the original values are never exposed.
   *
   * @param queryAttributes map of field name to clear-text search value
   * @return list of decrypted payloads matching the query
   */
  @PostMapping(ApiEndpoints.SEARCH)
  public List<DecryptedDataResponse> search(
      @RequestBody Map<String, String> queryAttributes, HttpServletRequest httpRequest)
      throws Exception {

    if (queryAttributes == null || queryAttributes.isEmpty()) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The search query cannot be empty");
    }

    // compute hashed indexes from plain-text attributes locally
    Map<String, String> indexHashes = indexHashService.generateCompositeIndexes(queryAttributes);

    if (indexHashes == null || indexHashes.isEmpty()) {
      throw new ResponseStatusException(
          HttpStatus.BAD_REQUEST, "Invalid or unsupported query attributes");
    }

    // log the search request with metadata
    auditLogger.logSearchRequest(
        httpRequest.getRemoteAddr(), httpRequest.getRequestURI(), indexHashes);

    List<EncryptedDataRecord> allEncryptedRecords =
        broadcastService.fetchFromAllXiNodes(indexHashes);

    return decryptionService.decrypt(allEncryptedRecords);
  }
}

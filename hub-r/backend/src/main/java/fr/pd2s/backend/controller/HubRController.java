package fr.pd2s.backend.controller;

import fr.pd2s.backend.hashing.IndexHashService;
import fr.pd2s.backend.model.DecryptedDataResponse;
import fr.pd2s.backend.model.EncryptedDataRecord;
import fr.pd2s.backend.service.DecryptionService;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

/**
 * Hub R REST controller.
 *
 * <p>Receives search requests from the client as clear-text query attributes, computes composite
 * hashed indexes locally (T13.1), queries Xi nodes with only those hashes (T13.2), decrypts the
 * retrieved payloads, and returns the decrypted JSON responses.
 */
@RestController
@RequestMapping("/hubr")
@RequiredArgsConstructor
public class HubRController {

  /** Service to decrypt AES keys and payloads */
  private final DecryptionService decryptionService;

  /** Service to compute composite hashed indexes from clear-text query attributes */
  private final IndexHashService indexHashService;

  private final RestTemplate restTemplate;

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
  @PostMapping("/search")
  public List<DecryptedDataResponse> search(
      @RequestBody Map<String, String> queryAttributes) {

    // compute hashed indexes from plain-text attributes locally
    Map<String, String> indexHashes = indexHashService.generateCompositeIndexes(queryAttributes);

    List<String> xiNodesUrls = List.of("http://localhost:8081/fetch"); // Mock URL for testing

    List<EncryptedDataRecord> allEncryptedRecords = new ArrayList<>();

    for (String url : xiNodesUrls) {
      try {
        // only the hashed map is transmitted; original values stay on R
        EncryptedDataRecord[] records =
            restTemplate.postForObject(url, indexHashes, EncryptedDataRecord[].class);
        if (records != null) {
          allEncryptedRecords.addAll(Arrays.asList(records));
        }
      } catch (RestClientException e) {
        // Xi node unreachable – skip and continue with remaining nodes
      }
    }

    return decryptionService.decrypt(allEncryptedRecords);
  }
}

package fr.pd2s.backend.controller;

import fr.pd2s.backend.model.DecryptedDataResponse;
import fr.pd2s.backend.model.EncryptedDataRecord;
import fr.pd2s.backend.service.DecryptionService;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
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
 * <p>Receives search requests from the client, queries Xi nodes, decrypts the retrieved payloads,
 * and returns decrypted JSON responses.
 */
@RestController
@RequestMapping("/hubr")
@RequiredArgsConstructor
public class HubRController {

  /** Service to decrypt AES keys and payloads */
  private final DecryptionService decryptionService;

  private final RestTemplate restTemplate;

  @PostMapping("/search")
  public List<DecryptedDataResponse> search(@RequestBody List<String> indexHashes) {

    List<String> xiNodesUrls = List.of("http://localhost:8081/fetch"); // Mock URL for testing

    List<EncryptedDataRecord> allEncryptedRecords = new ArrayList<>();

    for (String url : xiNodesUrls) {
      try {
        EncryptedDataRecord[] records =
            restTemplate.postForObject(url, indexHashes, EncryptedDataRecord[].class);
        if (records != null) {
          allEncryptedRecords.addAll(Arrays.asList(records));
        }
      } catch (RestClientException e) {
      }
    }

    return decryptionService.decrypt(allEncryptedRecords);
  }
}

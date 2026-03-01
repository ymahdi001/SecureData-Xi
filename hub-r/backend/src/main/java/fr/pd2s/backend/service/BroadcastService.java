package fr.pd2s.backend.service;

import fr.pd2s.backend.model.EncryptedDataRecord;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@Service
@RequiredArgsConstructor
public class BroadcastService {

  private final RestTemplate restTemplate;

  // TODO: Fetch Xi node URLs from an external configuration file
  // to allow real-time updates without restarting the application.
  @Value("${xi.nodes.urls:http://localhost:8081/api/fetch}")
  private List<String> xiNodesUrls;

  public List<EncryptedDataRecord> fetchFromAllXiNodes(Map<String, String> indexHashes) {
    List<CompletableFuture<List<EncryptedDataRecord>>> futures =
        xiNodesUrls.stream()
            .map(url -> CompletableFuture.supplyAsync(() -> fetchFromSingleNode(url, indexHashes)))
            .collect(Collectors.toList());

    return futures.stream()
        .map(CompletableFuture::join)
        .flatMap(List::stream)
        .collect(Collectors.toList());
  }

  /** Single thread */
  private List<EncryptedDataRecord> fetchFromSingleNode(
      String url, Map<String, String> indexHashes) {
    try {
      EncryptedDataRecord[] records =
          restTemplate.postForObject(url, indexHashes, EncryptedDataRecord[].class);

      if (records != null && records.length > 0) {
        return Arrays.asList(records);
      }
    } catch (RestClientException e) {
      // Client not reachable
    }

    return new ArrayList<>();
  }
}

package fr.pd2s.backend.service;

import fr.pd2s.backend.model.EncryptedDataRecord;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@Service
@RequiredArgsConstructor
public class BroadcastService {

  private final RestTemplate restTemplate;

  private final DynamicXiProvider dynamicXiProvider;

  private static final String FETCH_ENDPOINT = "/api/fetch";

  public List<EncryptedDataRecord> fetchFromAllXiNodes(Map<String, String> indexHashes) {
    List<String> currentList = dynamicXiProvider.getXiListUrls();

    List<CompletableFuture<List<EncryptedDataRecord>>> futures =
        currentList.stream()
            .map(url -> CompletableFuture.supplyAsync(() -> fetchFromSingleNode(url, indexHashes)))
            .collect(Collectors.toList());

    return futures.stream()
        .map(CompletableFuture::join)
        .flatMap(List::stream)
        .collect(Collectors.toList());
  }

  /** Single thread */
  private List<EncryptedDataRecord> fetchFromSingleNode(
      String baseUrl, Map<String, String> indexHashes) {
    String fullUrl = baseUrl + FETCH_ENDPOINT;

    try {
      EncryptedDataRecord[] records =
          restTemplate.postForObject(fullUrl, indexHashes, EncryptedDataRecord[].class);

      if (records != null && records.length > 0) {
        for (EncryptedDataRecord record : records) {
          record.setOrigin(baseUrl);
        }
        return Arrays.asList(records);
      }
    } catch (RestClientException e) {
      // Client not reachable
    }

    return new ArrayList<>();
  }
}

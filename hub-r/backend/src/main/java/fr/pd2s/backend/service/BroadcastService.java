package fr.pd2s.backend.service;

import fr.pd2s.backend.model.EncryptedDataRecord;
import fr.pd2s.backend.model.Xi;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class BroadcastService {

  private final RestTemplate restTemplate;

  private final DynamicXiProvider dynamicXiProvider;

  private static final String FETCH_ENDPOINT = "/api/fetch";

  public List<EncryptedDataRecord> fetchFromAllXiNodes(Map<String, String> indexHashes) {
    List<Xi> currentList = dynamicXiProvider.getXiListUrls();

    if (currentList == null || currentList.isEmpty()) {
      throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Xi list is empty");
    }

    AtomicInteger failureCount = new AtomicInteger(0);

    List<CompletableFuture<List<EncryptedDataRecord>>> futures =
        currentList.stream()
            .map(
                xi ->
                    CompletableFuture.supplyAsync(
                        () -> fetchFromSingleNode(xi, indexHashes, failureCount)))
            .collect(Collectors.toList());

    List<EncryptedDataRecord> allResults =
        futures.stream()
            .map(CompletableFuture::join)
            .flatMap(List::stream)
            .collect(Collectors.toList());

    if (failureCount.get() == currentList.size()) {
      throw new ResponseStatusException(
          HttpStatus.GATEWAY_TIMEOUT, "All the Xi are unreachable (Timeout)");
    }

    // Remove duplicates (keep the first occurrence)
    return new ArrayList<>(
        allResults.stream()
            .collect(
                Collectors.toMap(
                    EncryptedDataRecord::getId,
                    record -> record,
                    (existing, replacement) -> existing))
            .values());
  }

  /** Single thread */
  private List<EncryptedDataRecord> fetchFromSingleNode(
      Xi xi, Map<String, String> indexHashes, AtomicInteger failureCount) {
    String fullUrl = xi.url() + FETCH_ENDPOINT;

    try {
      EncryptedDataRecord[] records =
          restTemplate.postForObject(fullUrl, indexHashes, EncryptedDataRecord[].class);

      if (records != null && records.length > 0) {
        for (EncryptedDataRecord record : records) {
          if (xi.alias() != null) {
            record.setOrigin(xi.alias());
          } else {
            record.setOrigin(xi.url());
          }
        }
        return Arrays.asList(records);
      }
    } catch (RestClientException e) {
      // Client not reachable
      failureCount.incrementAndGet();
    }

    return new ArrayList<>();
  }
}

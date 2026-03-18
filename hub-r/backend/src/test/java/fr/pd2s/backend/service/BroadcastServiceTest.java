package fr.pd2s.backend.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import fr.pd2s.backend.model.EncryptedDataRecord;
import fr.pd2s.backend.model.Xi;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class BroadcastServiceTest {

  @Mock private DynamicXiProvider dynamicXiProvider;
  @Mock private RestTemplate restTemplate;

  @InjectMocks private BroadcastService broadcastService;

  @BeforeEach
  void setUp() {
    when(dynamicXiProvider.getXiListUrls())
        .thenReturn(List.of(new Xi("http://ip-x1", null), new Xi("http://ip-x2", null)));
  }

  @Test
  void shouldFetchAndAggregateRecordsFromMultipleNodes() {
    Map<String, String> searchHashes = Map.of("firstname", "hashed-john");

    EncryptedDataRecord[] responseNode1 = {
      EncryptedDataRecord.builder().id("1").tag("tag1").build()
    };
    EncryptedDataRecord[] responseNode2 = {
      EncryptedDataRecord.builder().id("2").tag("tag1").build(),
      EncryptedDataRecord.builder().id("3").tag("tag2").build()
    };

    when(restTemplate.postForObject(
            eq("http://ip-x1/api/fetch"), eq(searchHashes), eq(EncryptedDataRecord[].class)))
        .thenReturn(responseNode1);

    when(restTemplate.postForObject(
            eq("http://ip-x2/api/fetch"), eq(searchHashes), eq(EncryptedDataRecord[].class)))
        .thenReturn(responseNode2);

    List<EncryptedDataRecord> results = broadcastService.fetchFromAllXiNodes(searchHashes);

    assertEquals(3, results.size(), "Should combine records from all responsive nodes");
    assertEquals("1", results.get(0).getId());
    assertEquals("2", results.get(1).getId());
    assertEquals("3", results.get(2).getId());
  }

  @Test
  void shouldContinueProcessingWhenANodeIsUnreachable() {
    Map<String, String> searchHashes = Map.of("email", "hashed-email");

    // x1 is not reachable
    when(restTemplate.postForObject(
            eq("http://ip-x1/api/fetch"), eq(searchHashes), eq(EncryptedDataRecord[].class)))
        .thenThrow(new RestClientException("Connection refused"));

    EncryptedDataRecord[] responseNode2 = {
      EncryptedDataRecord.builder().id("99").tag("tag1").build()
    };

    // but x2 is
    when(restTemplate.postForObject(
            eq("http://ip-x2/api/fetch"), eq(searchHashes), eq(EncryptedDataRecord[].class)))
        .thenReturn(responseNode2);

    List<EncryptedDataRecord> results = broadcastService.fetchFromAllXiNodes(searchHashes);

    assertEquals(1, results.size(), "Should ignore the failed node and return partial results");
    assertEquals("99", results.get(0).getId());
  }

  @Test
  void shouldHandleNullResponsesGracefully() {
    Map<String, String> searchHashes = Map.of("city", "hashed-city");

    when(restTemplate.postForObject(
            any(String.class), eq(searchHashes), eq(EncryptedDataRecord[].class)))
        .thenReturn(null);

    List<EncryptedDataRecord> results = broadcastService.fetchFromAllXiNodes(searchHashes);

    assertTrue(results.isEmpty(), "Should return an empty list if no data is found");

    verify(restTemplate, times(2)).postForObject(any(String.class), any(), any());
  }

  @Test
  void shouldHandleLargeNumberOfXiNodes() {
    Map<String, String> searchHashes = Map.of("tag", "massive-search");

    List<Xi> hundredNodes = new ArrayList<>();
    for (int i = 0; i < 100; i++) {
      hundredNodes.add(new Xi("http://ip-x" + i + "/api/fetch", null));
    }
    when(dynamicXiProvider.getXiListUrls()).thenReturn(hundredNodes);

    when(restTemplate.postForObject(
            any(String.class), eq(searchHashes), eq(EncryptedDataRecord[].class)))
        .thenReturn(new EncryptedDataRecord[0]);

    List<EncryptedDataRecord> results = broadcastService.fetchFromAllXiNodes(searchHashes);

    assertTrue(results.isEmpty());
    verify(restTemplate, times(100))
        .postForObject(any(String.class), eq(searchHashes), eq(EncryptedDataRecord[].class));
  }

  @Test
  void shouldHandleMassiveDataPayload() {
    Map<String, String> searchHashes = Map.of("tag", "heavy-payload");

    int massiveAmount = 10_000;
    EncryptedDataRecord[] massiveResponse = new EncryptedDataRecord[massiveAmount];
    for (int i = 0; i < massiveAmount; i++) {
      massiveResponse[i] = EncryptedDataRecord.builder().id("ID-" + i).tag("tag").build();
    }

    when(restTemplate.postForObject(
            eq("http://ip-x1/api/fetch"), eq(searchHashes), eq(EncryptedDataRecord[].class)))
        .thenReturn(massiveResponse);

    when(restTemplate.postForObject(
            eq("http://ip-x2/api/fetch"), eq(searchHashes), eq(EncryptedDataRecord[].class)))
        .thenReturn(new EncryptedDataRecord[0]);

    List<EncryptedDataRecord> results = broadcastService.fetchFromAllXiNodes(searchHashes);

    assertEquals(massiveAmount, results.size(), "Should successfully aggregate 10,000 records");
    List<String> ids = results.stream().map(EncryptedDataRecord::getId).toList();
    assertTrue(ids.contains("ID-0"), "Must contain the first ID");
    assertTrue(ids.contains("ID-9999"), "Must contain the last ID");
  }

  @Test
  void shouldFetchDataFromOneNodeAmongOneHundred() {
    Map<String, String> searchHashes = Map.of("tag", "value");

    List<Xi> hundredNodes = new ArrayList<>();
    for (int i = 0; i < 100; i++) {
      hundredNodes.add(new Xi("http://ip-x" + i, null));
    }
    when(dynamicXiProvider.getXiListUrls()).thenReturn(hundredNodes);

    when(restTemplate.postForObject(
            any(String.class), eq(searchHashes), eq(EncryptedDataRecord[].class)))
        .thenReturn(new EncryptedDataRecord[0]);

    EncryptedDataRecord[] theFoundRecord = {
      EncryptedDataRecord.builder().id("33").tag("tag-found").build()
    };
    when(restTemplate.postForObject(
            eq("http://ip-x33/api/fetch"), eq(searchHashes), eq(EncryptedDataRecord[].class)))
        .thenReturn(theFoundRecord);

    List<EncryptedDataRecord> results = broadcastService.fetchFromAllXiNodes(searchHashes);

    assertEquals(1, results.size(), "Should find the only record among 100 nodes");
    assertEquals("33", results.get(0).getId());
  }

  @Test
  void shouldNotCreateDuplicatesWhenDataIsReplicatedOnMultipleNodes() {
    Map<String, String> searchHashes = Map.of("tag", "value");

    EncryptedDataRecord[] responseNode1 = {
      EncryptedDataRecord.builder().id("same").tag("tag1").build()
    };
    EncryptedDataRecord[] responseNode2 = {
      EncryptedDataRecord.builder().id("same").tag("tag1").build()
    };

    when(restTemplate.postForObject(
            eq("http://ip-x1/api/fetch"), eq(searchHashes), eq(EncryptedDataRecord[].class)))
        .thenReturn(responseNode1);
    when(restTemplate.postForObject(
            eq("http://ip-x2/api/fetch"), eq(searchHashes), eq(EncryptedDataRecord[].class)))
        .thenReturn(responseNode2);

    List<EncryptedDataRecord> results = broadcastService.fetchFromAllXiNodes(searchHashes);

    assertEquals(1, results.size(), "Aggregation should remove duplicate records based on ID");
  }

  @Test
  void shouldThrow500WhenNoXiNodesConfigured() {
    when(dynamicXiProvider.getXiListUrls()).thenReturn(List.of());

    ResponseStatusException exception =
        assertThrows(
            ResponseStatusException.class,
            () -> {
              broadcastService.fetchFromAllXiNodes(Map.of("tag", "test"));
            });

    assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, exception.getStatusCode());
  }

  @Test
  void shouldThrow504WhenAllXiNodesFail() {
    Map<String, String> searchHashes = Map.of("tag", "test");

    when(restTemplate.postForObject(
            any(String.class), eq(searchHashes), eq(EncryptedDataRecord[].class)))
        .thenThrow(new RestClientException("Timeout réseau"));

    ResponseStatusException exception =
        assertThrows(
            ResponseStatusException.class,
            () -> {
              broadcastService.fetchFromAllXiNodes(searchHashes);
            });

    assertEquals(HttpStatus.GATEWAY_TIMEOUT, exception.getStatusCode());
  }

  @Test
  void shouldContinueProcessingWhenANodeReturnsMalformedJson() {
    Map<String, String> searchHashes = Map.of("email", "hashed-email");

    when(restTemplate.postForObject(
            eq("http://ip-x1/api/fetch"), eq(searchHashes), eq(EncryptedDataRecord[].class)))
        .thenThrow(new RestClientException("Could not extract response: JSON parse error"));

    EncryptedDataRecord[] responseNode2 = {
      EncryptedDataRecord.builder().id("77").tag("tag-valid").build()
    };
    when(restTemplate.postForObject(
            eq("http://ip-x2/api/fetch"), eq(searchHashes), eq(EncryptedDataRecord[].class)))
        .thenReturn(responseNode2);

    List<EncryptedDataRecord> results = broadcastService.fetchFromAllXiNodes(searchHashes);

    assertEquals(1, results.size(), "Must ignore the node that returned corrupted data");
    assertEquals("77", results.get(0).getId());
  }

  @Test
  void shouldSaveOriginOfMultipleXi() {
    Map<String, String> searchHashes = Map.of("firstname", "hashed-john");

    EncryptedDataRecord[] responseNode1 = {
      EncryptedDataRecord.builder().id("1").tag("tag1").build()
    };
    EncryptedDataRecord[] responseNode2 = {
      EncryptedDataRecord.builder().id("2").tag("tag1").build(),
      EncryptedDataRecord.builder().id("3").tag("tag2").build()
    };
    EncryptedDataRecord[] responseNode3 = {};
    EncryptedDataRecord[] responseNode4 = {
      EncryptedDataRecord.builder().id("5").tag("tag5").build(),
      EncryptedDataRecord.builder().id("6").tag("tag2").build()
    };

    when(dynamicXiProvider.getXiListUrls())
        .thenReturn(
            List.of(
                new Xi("http://ip-x1", null),
                new Xi("http://ip-x2", null),
                new Xi("http://ip-x3", null),
                new Xi("http://ip-x4", null)));

    when(restTemplate.postForObject(
            eq("http://ip-x1/api/fetch"), eq(searchHashes), eq(EncryptedDataRecord[].class)))
        .thenReturn(responseNode1);

    when(restTemplate.postForObject(
            eq("http://ip-x2/api/fetch"), eq(searchHashes), eq(EncryptedDataRecord[].class)))
        .thenReturn(responseNode2);

    when(restTemplate.postForObject(
            eq("http://ip-x3/api/fetch"), eq(searchHashes), eq(EncryptedDataRecord[].class)))
        .thenReturn(responseNode3);

    when(restTemplate.postForObject(
            eq("http://ip-x4/api/fetch"), eq(searchHashes), eq(EncryptedDataRecord[].class)))
        .thenReturn(responseNode4);

    List<EncryptedDataRecord> results = broadcastService.fetchFromAllXiNodes(searchHashes);

    assertEquals(5, results.size(), "Should combine records from all responsive nodes");
    assertEquals("http://ip-x1", results.get(0).getOrigin());
    assertEquals("http://ip-x2", results.get(1).getOrigin());
    assertEquals("http://ip-x2", results.get(2).getOrigin());
    assertEquals("http://ip-x4", results.get(3).getOrigin());
    assertEquals("http://ip-x4", results.get(4).getOrigin());
  }
}

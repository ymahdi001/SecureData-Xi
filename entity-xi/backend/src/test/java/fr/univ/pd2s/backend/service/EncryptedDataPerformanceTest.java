package fr.univ.pd2s.backend.service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import fr.univ.pd2s.backend.model.EncryptionBatchRequest;
import fr.univ.pd2s.backend.repository.EncryptedDataRepository;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest
@Tag("performance")
@EnabledIfSystemProperty(named = "runPerf", matches = "true")
@ActiveProfiles("test")
public class EncryptedDataPerformanceTest {
  @Autowired private EncryptedDataService encryptedDataService;

  @MockitoBean private EncryptedDataRepository repository;

  @Test
  void test_1K_Data() {
    int dataSize = 1000;

    List<Map<String, String>> data =
        IntStream.range(0, dataSize)
            .mapToObj(
                i ->
                    Map.of(
                        "firstname", "test" + i,
                        "lastname", "tester" + i,
                        "email", "test" + i + "@example.com"))
            .toList();

    EncryptionBatchRequest request = new EncryptionBatchRequest(data, "TAG1");

    long startTime = System.currentTimeMillis();
    encryptedDataService.encryptAndStoreBatch(request);
    long endTime = System.currentTimeMillis();
    long duration = endTime - startTime;

    System.out.println("Time taken to encrypt and store 1K data: " + duration + " ms");

    verify(repository, times(dataSize)).save(any());
  }

  @Test
  void test_10K_Data() {
    int dataSize = 10000;

    List<Map<String, String>> data =
        IntStream.range(0, dataSize)
            .mapToObj(
                i ->
                    Map.of(
                        "firstname", "test" + i,
                        "lastname", "tester" + i,
                        "email", "test" + i + "@example.com"))
            .toList();

    EncryptionBatchRequest request = new EncryptionBatchRequest(data, "TAG1");

    long startTime = System.currentTimeMillis();
    encryptedDataService.encryptAndStoreBatch(request);
    long endTime = System.currentTimeMillis();
    long duration = endTime - startTime;

    System.out.println("Time taken to encrypt and store 10K data: " + duration + " ms");

    verify(repository, times(dataSize)).save(any());
  }

  @Test
  void test_100K_Data() {
    int dataSize = 100000;

    List<Map<String, String>> data =
        IntStream.range(0, dataSize)
            .mapToObj(
                i ->
                    Map.of(
                        "firstname", "test" + i,
                        "lastname", "tester" + i,
                        "email", "test" + i + "@example.com"))
            .toList();

    EncryptionBatchRequest request = new EncryptionBatchRequest(data, "TAG1");

    long startTime = System.currentTimeMillis();
    encryptedDataService.encryptAndStoreBatch(request);
    long endTime = System.currentTimeMillis();
    long duration = endTime - startTime;

    System.out.println("Time taken to encrypt and store 100K data: " + duration + " ms");

    verify(repository, times(dataSize)).save(any());
  }

  @Test
  void test_250K_Data() {
    int dataSize = 250000;

    List<Map<String, String>> data =
        IntStream.range(0, dataSize)
            .mapToObj(
                i ->
                    Map.of(
                        "firstname", "test" + i,
                        "lastname", "tester" + i,
                        "email", "test" + i + "@example.com"))
            .toList();

    EncryptionBatchRequest request = new EncryptionBatchRequest(data, "TAG1");

    long startTime = System.currentTimeMillis();
    encryptedDataService.encryptAndStoreBatch(request);
    long endTime = System.currentTimeMillis();
    long duration = endTime - startTime;

    System.out.println("Time taken to encrypt and store 250K data: " + duration + " ms");

    verify(repository, times(dataSize)).save(any());
  }
}

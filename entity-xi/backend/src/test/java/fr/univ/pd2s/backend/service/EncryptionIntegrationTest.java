package fr.univ.pd2s.backend.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import fr.univ.pd2s.backend.model.EncryptedData;
import fr.univ.pd2s.backend.model.EncryptionBatchRequest;
import fr.univ.pd2s.backend.repository.EncryptedDataRepository;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest
@ActiveProfiles("test")
public class EncryptionIntegrationTest {
  @Autowired private EncryptedDataService encryptedDataService;

  @MockitoBean private EncryptedDataRepository repository;

  @Test
  void test_shouldEncryptAndStoreData() {
    String sensitiveData = "This is a sensitive Data";
    Map<String, String> attributes1 =
        Map.of(
            "firstname", "test",
            "lastname", "tester",
            "email", "test@example.com",
            "rib", sensitiveData);
    Map<String, String> attributes2 =
        Map.of(
            "firstname", "test2",
            "lastname", "tester2",
            "email", "test@example.com",
            "rib", sensitiveData);

    encryptedDataService.encryptAndStoreBatch(
        new EncryptionBatchRequest(List.of(attributes1, attributes2), "TAG1"));

    ArgumentCaptor<EncryptedData> encryptedDataCaptor =
        ArgumentCaptor.forClass(EncryptedData.class);
    verify(repository, times(2)).save(encryptedDataCaptor.capture());

    List<EncryptedData> savedData = encryptedDataCaptor.getAllValues();

    // Assert that the encrypted payloads, encrypted keys, and IVs are different for the two
    // entries, confirming unique encryption results.
    assertNotEquals(savedData.get(0).getEncryptedPayload(), savedData.get(1).getEncryptedPayload());
    assertNotEquals(savedData.get(0).getEncryptedKs(), savedData.get(1).getEncryptedKs());
    assertNotEquals(savedData.get(0).getIv(), savedData.get(1).getIv());

    for (EncryptedData data : savedData) {
      assertFalse(
          data.getEncryptedPayload().contains(sensitiveData),
          "Encrypted payload should not contain the original sensitive data");

      data.getIndexHash()
          .values()
          .forEach(
              index -> {
                assertFalse(
                    index.contains(sensitiveData),
                    "Index hash should not contain the original sensitive data");
              });

      assertNotNull(data.getEncryptedKs(), "Encrypted key should not be null");
      assertNotNull(data.getIv(), "IV should not be null");
    }
  }
}

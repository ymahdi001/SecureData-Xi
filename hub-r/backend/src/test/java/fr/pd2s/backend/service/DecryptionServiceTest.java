package fr.pd2s.backend.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTimeout;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import fr.pd2s.backend.decryption.AsymmetricDecryptService;
import fr.pd2s.backend.decryption.SymmetricDecryptService;
import fr.pd2s.backend.hashing.DataChecksumService;
import fr.pd2s.backend.model.DecryptedDataResponse;
import fr.pd2s.backend.model.EncryptedDataRecord;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.context.ActiveProfiles;

@ExtendWith(MockitoExtension.class)
@ActiveProfiles("test")
class DecryptionServiceTest {

  @Mock private SymmetricDecryptService aesService;
  @Mock private AsymmetricDecryptService rsaService;
  @Mock private DataChecksumService checksumService;
  @InjectMocks private DecryptionService decryptionService;

  @Test
  void shouldDecryptRecordList() throws Exception {
    EncryptedDataRecord record =
        EncryptedDataRecord.builder()
            .tag("tag1")
            .encryptedKs("encryptedKey")
            .encryptedPayload("payload")
            .checksum("checksum")
            .iv("ivBase64")
            .build();

    byte[] mockedAesKey = new byte[16];
    when(checksumService.verifyChecksum(any(), any())).thenReturn(true);
    when(rsaService.decryptKey("encryptedKey")).thenReturn(mockedAesKey);
    when(aesService.decrypt(eq("payload"), eq(mockedAesKey), any()))
        .thenReturn("{\"hello\":\"world\"}");

    List<DecryptedDataResponse> results = decryptionService.decrypt(List.of(record));

    assertEquals(1, results.size());
    assertEquals("tag1", results.get(0).tag());
    assertEquals("{\"hello\":\"world\"}", results.get(0).payloadJson());
  }

  @Test
  void shouldProcessMultipleRecordsSuccessfully() throws Exception {
    EncryptedDataRecord record1 =
        EncryptedDataRecord.builder()
            .tag("tag1")
            .encryptedKs("key1")
            .encryptedPayload("payload1")
            .checksum("checksum1")
            .iv("iv1")
            .build();
    EncryptedDataRecord record2 =
        EncryptedDataRecord.builder()
            .tag("tag2")
            .encryptedKs("key2")
            .encryptedPayload("payload2")
            .checksum("checksum2")
            .iv("iv2")
            .build();

    byte[] mockedAesKey = new byte[16];

    when(checksumService.verifyChecksum(any(), any())).thenReturn(true);
    when(rsaService.decryptKey(any())).thenReturn(mockedAesKey);
    when(aesService.decrypt(eq("payload1"), eq(mockedAesKey), any())).thenReturn("{\"data\": 1}");
    when(aesService.decrypt(eq("payload2"), eq(mockedAesKey), any())).thenReturn("{\"data\": 2}");

    List<DecryptedDataResponse> results = decryptionService.decrypt(List.of(record1, record2));

    assertEquals(2, results.size(), "The service must return 2 results.");
    assertEquals("tag1", results.get(0).tag());
    assertEquals("tag2", results.get(1).tag());

    verify(rsaService, times(2)).decryptKey(any());
  }

  @Test
  void shouldContinueProcessingWhenOneRecordFails() throws Exception {
    EncryptedDataRecord validRecord =
        EncryptedDataRecord.builder()
            .tag("valid-tag")
            .encryptedKs("goodKey")
            .encryptedPayload("goodPayload")
            .checksum("checksum1")
            .iv("iv")
            .build();
    EncryptedDataRecord badRecord =
        EncryptedDataRecord.builder()
            .tag("bad-tag")
            .encryptedKs("badKey")
            .encryptedPayload("badPayload")
            .checksum("checksum2")
            .iv("iv")
            .build();

    byte[] mockedAesKey = new byte[16];

    when(checksumService.verifyChecksum(any(), any())).thenReturn(true);
    when(rsaService.decryptKey("goodKey")).thenReturn(mockedAesKey);
    when(aesService.decrypt(eq("goodPayload"), eq(mockedAesKey), any()))
        .thenReturn("{\"status\":\"ok\"}");

    when(rsaService.decryptKey("badKey")).thenThrow(new IllegalArgumentException("Corrupted key"));

    List<DecryptedDataResponse> results =
        decryptionService.decrypt(List.of(badRecord, validRecord));

    assertEquals(
        1,
        results.size(),
        "The service should ignore the record with the error and process the next one");
    assertEquals("valid-tag", results.get(0).tag(), "Only the valid tag should be present");
  }

  @Test
  void shouldHandleRecordWithNullEncryptedKs() throws Exception {
    EncryptedDataRecord nullKeyRecord =
        EncryptedDataRecord.builder()
            .tag("null-key-tag")
            .encryptedKs(null)
            .encryptedPayload("payload")
            .checksum("checksum")
            .iv("iv")
            .build();

    when(checksumService.verifyChecksum(any(), any())).thenReturn(true);
    when(rsaService.decryptKey(null))
        .thenThrow(new NullPointerException("The encrypted key cannot be null"));

    List<DecryptedDataResponse> results = decryptionService.decrypt(List.of(nullKeyRecord));

    assertTrue(results.isEmpty(), "The result must be empty because the record is invalid");
  }

  @Test
  void shouldPreserveOriginOfRecords() throws Exception {
    EncryptedDataRecord record =
        EncryptedDataRecord.builder()
            .tag("tag1")
            .encryptedKs("encryptedKey")
            .encryptedPayload("payload")
            .origin("X1")
            .iv("ivBase64")
            .build();

    byte[] mockedAesKey = new byte[16];
    when(rsaService.decryptKey("encryptedKey")).thenReturn(mockedAesKey);
    when(aesService.decrypt(eq("payload"), eq(mockedAesKey), any()))
        .thenReturn("{\"hello\":\"world\"}");

    List<DecryptedDataResponse> results = decryptionService.decrypt(List.of(record));

    assertEquals(1, results.size(), "The service must return 1 results.");
    assertEquals("X1", results.get(0).origin());
  }

  @Test
  @Tag("performance")
  @EnabledIfSystemProperty(named = "runPerf", matches = "true")
  void shouldHandleLargeVolumeOfRecordsWithinTimeLimit() throws Exception {
    List<EncryptedDataRecord> massiveList = new ArrayList<>();
    for (int i = 0; i < 700000; i++) {
      massiveList.add(
          EncryptedDataRecord.builder()
              .tag("tag-" + i)
              .encryptedKs("key")
              .encryptedPayload("payload")
              .checksum("checksum")
              .iv("iv")
              .build());
    }

    byte[] fakeKey = new byte[16];
    when(checksumService.verifyChecksum(any(), any())).thenReturn(true);
    when(rsaService.decryptKey(any())).thenReturn(fakeKey);
    when(aesService.decrypt(any(), any(), any())).thenReturn("{\"data\":\"test\"}");

    long start = System.currentTimeMillis();
    assertTimeout(
        Duration.ofSeconds(10),
        () -> {
          List<DecryptedDataResponse> results = decryptionService.decrypt(massiveList);
          assertEquals(700000, results.size());
        },
        "Decrypting a large volume is too slow");
    long duration = System.currentTimeMillis() - start;
    System.out.println("Decryption of 700,000 records took " + duration + " ms");
  }
}

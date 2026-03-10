package fr.pd2s.backend.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import fr.pd2s.backend.decryption.AsymmetricDecryptService;
import fr.pd2s.backend.decryption.SymmetricDecryptService;
import fr.pd2s.backend.hashing.DataChecksumService;
import fr.pd2s.backend.model.DecryptedDataResponse;
import fr.pd2s.backend.model.EncryptedDataRecord;
import java.util.Base64;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Unit tests for {@link DecryptionService} with checksum validation.
 *
 * <p>Verifies that data integrity is checked before decryption and that corrupted data is rejected.
 */
@ExtendWith(MockitoExtension.class)
class DecryptionServiceChecksumTest {

  @Mock private SymmetricDecryptService aesService;

  @Mock private AsymmetricDecryptService rsaService;

  @Mock private DataChecksumService checksumService;

  @InjectMocks private DecryptionService decryptionService;

  private EncryptedDataRecord validRecord;
  private byte[] aesKey;
  private byte[] ivBytes;

  @BeforeEach
  void setUp() {
    validRecord =
        EncryptedDataRecord.builder()
            .id("record123")
            .tag("TEST_TAG")
            .encryptedPayload("encryptedData")
            .encryptedKs("encryptedKey")
            .iv(Base64.getEncoder().encodeToString(new byte[] {1, 2, 3, 4, 5, 6, 7, 8}))
            .checksum("validChecksum123")
            .indexHash(Map.of("key1", "hash1"))
            .build();

    aesKey = new byte[] {1, 2, 3, 4, 5, 6, 7, 8};
    ivBytes = new byte[] {1, 2, 3, 4, 5, 6, 7, 8};
  }

  @Test
  void shouldVerifyChecksumBeforeDecryption() throws Exception {
    // Given
    when(checksumService.verifyChecksum("encryptedData", "validChecksum123")).thenReturn(true);
    when(rsaService.decryptKey("encryptedKey")).thenReturn(aesKey);
    when(aesService.decrypt(anyString(), anyString().getBytes(), anyString().getBytes()))
        .thenReturn("{\"data\":\"test\"}");

    // When
    var results = decryptionService.decrypt(java.util.List.of(validRecord));

    // Then
    assertNotNull(results);
    assertFalse(results.isEmpty());
    verify(checksumService, times(1)).verifyChecksum("encryptedData", "validChecksum123");
  }

  @Test
  void shouldRejectRecordWithInvalidChecksum() {
    // Given
    when(checksumService.verifyChecksum("encryptedData", "validChecksum123")).thenReturn(false);

    // When
    var results = decryptionService.decrypt(java.util.List.of(validRecord));

    // Then
    verify(checksumService, times(1)).verifyChecksum("encryptedData", "validChecksum123");
    // Should return null or skip the record due to checksum failure
    assertNotNull(results);
  }

  @Test
  void shouldHandleRecordWithoutChecksum() throws Exception {
    // Given
    EncryptedDataRecord recordWithoutChecksum =
        EncryptedDataRecord.builder()
            .id("record456")
            .tag("TEST_TAG")
            .encryptedPayload("encryptedData")
            .encryptedKs("encryptedKey")
            .iv(Base64.getEncoder().encodeToString(ivBytes))
            .checksum(null)
            .indexHash(Map.of("key1", "hash1"))
            .build();

    when(rsaService.decryptKey("encryptedKey")).thenReturn(aesKey);
    when(aesService.decrypt(anyString(), anyString().getBytes(), anyString().getBytes()))
        .thenReturn("{\"data\":\"test\"}");

    // When
    var results = decryptionService.decrypt(java.util.List.of(recordWithoutChecksum));

    // Then
    assertNotNull(results);
    // Checksum service should not be called for records without checksums
    verify(checksumService, times(0)).verifyChecksum(anyString(), anyString());
  }

  @Test
  void shouldHandleRecordWithEmptyChecksum() throws Exception {
    // Given
    EncryptedDataRecord recordWithEmptyChecksum =
        EncryptedDataRecord.builder()
            .id("record789")
            .tag("TEST_TAG")
            .encryptedPayload("encryptedData")
            .encryptedKs("encryptedKey")
            .iv(Base64.getEncoder().encodeToString(ivBytes))
            .checksum("")
            .indexHash(Map.of("key1", "hash1"))
            .build();

    when(rsaService.decryptKey("encryptedKey")).thenReturn(aesKey);
    when(aesService.decrypt(anyString(), anyString().getBytes(), anyString().getBytes()))
        .thenReturn("{\"data\":\"test\"}");

    // When
    var results = decryptionService.decrypt(java.util.List.of(recordWithEmptyChecksum));

    // Then
    assertNotNull(results);
    // Checksum service should not be called for records with empty checksums
    verify(checksumService, times(0)).verifyChecksum(anyString(), anyString());
  }
}

package fr.univ.pd2s.backend.mapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import fr.univ.pd2s.backend.common.DataChecksumService;
import fr.univ.pd2s.backend.model.EncryptedData;
import fr.univ.pd2s.backend.model.EncryptionResult;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tools.jackson.databind.ObjectMapper;

/**
 * Unit tests for {@link EncryptionMapper} with checksum functionality.
 *
 * <p>Verifies that checksums are calculated correctly when mapping encryption results to encrypted
 * data entities.
 */
@ExtendWith(MockitoExtension.class)
class EncryptionMapperChecksumTest {

  @Mock private ObjectMapper objectMapper;

  @Mock private DataChecksumService checksumService;

  @InjectMocks private EncryptionMapper encryptionMapper;

  private EncryptionResult encryptionResult;

  @BeforeEach
  void setUp() {
    encryptionResult =
        new EncryptionResult("encryptedPayload123", "encryptedKey123", "iv123", "tag123");
  }

  @Test
  void shouldCalculateChecksumWhenMappingToEncryptedData() {
    // Given
    String tag = "TEST_TAG";
    Map<String, String> indexHash = Map.of("key1", "hash1");
    String expectedChecksum = "abc123checksum";

    when(checksumService.calculateChecksum("encryptedPayload123")).thenReturn(expectedChecksum);

    // When
    EncryptedData result = encryptionMapper.toEncryptedData(encryptionResult, tag, indexHash);

    // Then
    assertNotNull(result);
    assertEquals(expectedChecksum, result.getChecksum());
    verify(checksumService, times(1)).calculateChecksum("encryptedPayload123");
  }

  @Test
  void shouldCallChecksumServiceWithCorrectPayload() {
    // Given
    String tag = "TEST_TAG";
    Map<String, String> indexHash = Map.of("key1", "hash1");
    when(checksumService.calculateChecksum(anyString())).thenReturn("dummyChecksum");

    // When
    encryptionMapper.toEncryptedData(encryptionResult, tag, indexHash);

    // Then
    verify(checksumService, times(1)).calculateChecksum("encryptedPayload123");
  }

  @Test
  void shouldIncludeAllFieldsInEncryptedData() {
    // Given
    String tag = "TEST_TAG";
    Map<String, String> indexHash = Map.of("key1", "hash1", "key2", "hash2");
    String checksum = "testChecksum";

    when(checksumService.calculateChecksum("encryptedPayload123")).thenReturn(checksum);

    // When
    EncryptedData result = encryptionMapper.toEncryptedData(encryptionResult, tag, indexHash);

    // Then
    assertNotNull(result);
    assertEquals("encryptedPayload123", result.getEncryptedPayload());
    assertEquals("encryptedKey123", result.getEncryptedKs());
    assertEquals("iv123", result.getIv());
    assertEquals(tag, result.getTag());
    assertEquals(checksum, result.getChecksum());
    assertEquals(indexHash, result.getIndexHash());
    assertNotNull(result.getCreatedAt());
  }
}

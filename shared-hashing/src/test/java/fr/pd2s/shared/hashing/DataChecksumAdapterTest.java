package fr.pd2s.shared.hashing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for {@link DataChecksumAdapter}.
 *
 * <p>Verifies that data integrity checksums are calculated correctly and consistently using SHA-256.
 */
class DataChecksumAdapterTest {

  private DataChecksumAdapter checksumService;

  @BeforeEach
  void setUp() {
    checksumService = new DataChecksumAdapter();
  }

  @Test
  void shouldCalculateChecksumForSimpleString() {
    String data = "hello world";
    String checksum = checksumService.calculateChecksum(data);

    // SHA-256 of "hello world"
    assertEquals(
        "b94d27b9934d3e08a52e52d7da7dabfac484efe37a5380ee9088f7ace2efcde9", checksum);
    assertEquals(64, checksum.length()); // SHA-256 produces 64 hex characters
  }

  @Test
  void shouldCalculateChecksumForEncryptedPayload() {
    String encryptedPayload = "U2FsdGVkX1+QJKJK5kN...EncryptedData...";
    String checksum = checksumService.calculateChecksum(encryptedPayload);

    // Should produce a valid 64-character hex string
    assertEquals(64, checksum.length());
    assertTrue(checksum.matches("^[a-f0-9]{64}$"));
  }

  @Test
  void shouldBeDeterministic() {
    String data = "test data for checksum";
    String checksum1 = checksumService.calculateChecksum(data);
    String checksum2 = checksumService.calculateChecksum(data);

    assertEquals(checksum1, checksum2);
  }

  @Test
  void shouldProduceDifferentChecksumsForDifferentData() {
    String data1 = "data version 1";
    String data2 = "data version 2";

    String checksum1 = checksumService.calculateChecksum(data1);
    String checksum2 = checksumService.calculateChecksum(data2);

    assertFalse(checksum1.equals(checksum2));
  }

  @Test
  void shouldVerifyValidChecksum() {
    String data = "important encrypted data";
    String checksum = checksumService.calculateChecksum(data);

    assertTrue(checksumService.verifyChecksum(data, checksum));
  }

  @Test
  void shouldRejectInvalidChecksum() {
    String data = "important encrypted data";
    String wrongChecksum = "0000000000000000000000000000000000000000000000000000000000000000";

    assertFalse(checksumService.verifyChecksum(data, wrongChecksum));
  }

  @Test
  void shouldDetectDataTampering() {
    String originalData = "original encrypted payload";
    String checksum = checksumService.calculateChecksum(originalData);

    String tamperedData = "tampered encrypted payload";

    assertFalse(checksumService.verifyChecksum(tamperedData, checksum));
  }

  @Test
  void shouldThrowExceptionForNullData() {
    assertThrows(IllegalArgumentException.class, () -> checksumService.calculateChecksum(null));
  }

  @Test
  void shouldReturnFalseForNullDataInVerification() {
    assertFalse(checksumService.verifyChecksum(null, "someChecksum"));
  }

  @Test
  void shouldReturnFalseForNullChecksumInVerification() {
    assertFalse(checksumService.verifyChecksum("someData", null));
  }

  @Test
  void shouldHandleEmptyString() {
    String emptyData = "";
    String checksum = checksumService.calculateChecksum(emptyData);

    // SHA-256 of empty string
    assertEquals(
        "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855", checksum);
    assertTrue(checksumService.verifyChecksum(emptyData, checksum));
  }
}

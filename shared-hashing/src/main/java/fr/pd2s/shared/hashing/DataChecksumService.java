package fr.pd2s.shared.hashing;

/**
 * Service for calculating and verifying data integrity checksums.
 *
 * <p>Provides methods to:
 *
 * <ul>
 *   <li>Calculate SHA-256 checksum of encrypted payload data
 *   <li>Verify data integrity by comparing checksums
 * </ul>
 *
 * <p>This service is shared between Xi nodes and Hub-R to ensure consistent checksum calculation
 * and verification across the distributed system.
 */
public interface DataChecksumService {

  /**
   * Calculates a SHA-256 checksum of the provided data.
   *
   * @param data the data to checksum (typically an encrypted payload)
   * @return the hex-encoded SHA-256 checksum
   * @throws IllegalArgumentException if data is null
   */
  String calculateChecksum(String data);

  /**
   * Verifies that the provided data matches the expected checksum.
   *
   * @param data the data to verify
   * @param expectedChecksum the expected checksum to compare against
   * @return true if the calculated checksum matches the expected checksum, false otherwise
   */
  boolean verifyChecksum(String data, String expectedChecksum);
}

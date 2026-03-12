package fr.pd2s.shared.hashing;

/**
 * SHA-256 implementation of {@link DataChecksumService}.
 *
 * <p>Uses the existing {@link HashFunctionSha256Adapter} to calculate checksums for data integrity
 * verification. This ensures consistency with other hashing operations in the system.
 */
public class DataChecksumAdapter implements DataChecksumService {

  private final HashFunction hashFunction;

  /** Default constructor that uses SHA-256 for checksum calculation. */
  public DataChecksumAdapter() {
    this.hashFunction = new HashFunctionSha256Adapter();
  }

  /**
   * Constructor for dependency injection with custom hash function.
   *
   * @param hashFunction the hash function to use for checksum calculation
   */
  public DataChecksumAdapter(HashFunction hashFunction) {
    this.hashFunction = hashFunction;
  }

  @Override
  public String calculateChecksum(String data) {
    if (data == null) {
      throw new IllegalArgumentException("Data cannot be null");
    }
    return hashFunction.hash(data);
  }

  @Override
  public boolean verifyChecksum(String data, String expectedChecksum) {
    if (data == null || expectedChecksum == null) {
      return false;
    }
    String calculatedChecksum = calculateChecksum(data);
    return calculatedChecksum.equals(expectedChecksum);
  }
}

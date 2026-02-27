package fr.pd2s.shared.hashing;

/**
 * Contract for hashing clear-text values to produce secure, non-reversible indexes.
 *
 * <p>Implementations must produce a deterministic, non-reversible hash (e.g. SHA-256) so that the
 * same input always yields the same output, enabling equality-based search without exposing the
 * original content.
 */
public interface HashFunction {

  /**
   * Hashes a clear-text value.
   *
   * @param clearValue the value to hash
   * @return the hex-encoded hash of the input
   */
  String hash(String clearValue);
}

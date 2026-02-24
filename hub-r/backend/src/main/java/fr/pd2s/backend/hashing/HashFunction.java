package fr.pd2s.backend.hashing;

/**
 * Contract for hashing clear-text values to produce secure, non-reversible indexes.
 *
 * <p>Used by Hub R to compute query index hashes locally before sending them to Xi nodes,
 * ensuring the original content is never exposed over the network.
 */
public interface HashFunction {

  /**
   * Hashes a clear-text value.
   *
   * @param clearValue the value to hash
   * @return the hex-encoded SHA-256 hash of the input
   */
  String hash(String clearValue);
}

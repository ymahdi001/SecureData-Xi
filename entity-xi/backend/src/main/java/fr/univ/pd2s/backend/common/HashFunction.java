package fr.univ.pd2s.backend.common;

/**
 * Contract for hashing values to generate secure indexes.
 *
 * <p>Implementations are responsible for producing a non-reversible hash (e.g., SHA-256) of a given
 * clear text value, suitable for indexing encrypted data without exposing the original content.
 */
public interface HashFunction {

  /**
   * Hashes a clear text value.
   *
   * @param clearValue the value to hash
   * @return the hashed representation (hex or Base64)
   */
  String hash(String clearValue);
}

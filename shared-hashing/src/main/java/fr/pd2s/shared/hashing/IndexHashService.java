package fr.pd2s.shared.hashing;

import java.util.Map;

/**
 * Service contract for generating composite hash indexes from payload attributes.
 *
 * <p>Used to create non-reversible indexes that allow secure searching of encrypted data without
 * revealing the original content. Both the index key and its value are hashed.
 */
public interface IndexHashService {

  /**
   * Generates composite hashed indexes based on the provided attributes.
   *
   * <p>Only indexes whose every constituent field is present in {@code attributes} will produce an
   * entry in the result map. Partial matches are silently skipped.
   *
   * @param attributes a map of field name → clear-text value
   * @return a map of hashed composite key → hashed value
   */
  Map<String, String> generateCompositeIndexes(Map<String, String> attributes);
}

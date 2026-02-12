package fr.univ.pd2s.backend.common;

import java.util.Map;

/**
 * Service contract for generating composite hash indexes from payload attributes.
 *
 * <p>Used to create non-reversible indexes that allow secure searching of encrypted data without
 * revealing the original content.
 */
public interface IndexHashService {

  /**
   * Generates composite hash indexes based on the provided attributes.
   *
   * @param attributes a map of attribute names to their clear text values
   * @return a map where each key is a composite index identifier and each value is the hashed value
   */
  Map<String, String> generateCompositeIndexes(Map<String, String> attributes);
}

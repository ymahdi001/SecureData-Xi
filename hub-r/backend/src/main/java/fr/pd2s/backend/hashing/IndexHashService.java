package fr.pd2s.backend.hashing;

import java.util.Map;

/**
 * Service contract for generating composite hashed indexes from query attributes.
 *
 * <p>Hub R uses this service to compute indexes locally from clear-text query parameters before
 * sending them to Xi nodes, so that the original attribute values are never transmitted.
 */
public interface IndexHashService {

  /**
   * Generates composite hashed indexes from the provided query attributes.
   *
   * <p>Only indexes whose every constituent field is present in {@code queryAttributes} will
   * produce an entry in the result map.
   *
   * @param queryAttributes map of field name → clear-text value (e.g. {@code {firstname: "John"}})
   * @return map of composite index key → hashed value (e.g. {@code {firstname_lastname:
   *     "a3f4..."}})
   */
  Map<String, String> generateCompositeIndexes(Map<String, String> queryAttributes);
}

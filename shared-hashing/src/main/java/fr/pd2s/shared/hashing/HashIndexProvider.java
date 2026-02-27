package fr.pd2s.shared.hashing;

import java.util.List;

/**
 * Provides the composite hash-index definitions used by {@link CompositeHashIndexAdapter}.
 *
 * <p>Implementations are typically configuration beans (e.g. loaded from a properties file) that
 * list which field combinations form a composite index.
 *
 * <p>Example: {@code [[firstname, lastname], [email, city]]}
 */
public interface HashIndexProvider {

  /**
   * Returns the list of composite index definitions.
   *
   * @return an unmodifiable list of composite indexes, where each inner list contains the field
   *     names that form one composite index
   */
  List<List<String>> getHashIndexes();
}

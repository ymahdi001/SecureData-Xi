package fr.pd2s.shared.hashing;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Computes composite hashed indexes from clear-text attributes.
 *
 * <p>For each composite index defined by the {@link HashIndexProvider}:
 *
 * <ol>
 *   <li>Verify that all constituent fields are present in the provided attributes map.
 *   <li>Concatenate the field values in the order defined by the index.
 *   <li>Apply SHA-256 hashing to the concatenated value → <em>anonymous value</em>.
 *   <li>Apply SHA-256 hashing to the composite key name → <em>anonymous key</em>.
 * </ol>
 *
 * <p>Both the key and the value are hashed so that stored indexes reveal no information about which
 * fields were indexed or what values were stored. This class contains no framework-specific
 * annotations so it can be used in any context (Spring, tests, etc.).
 */
public class CompositeHashIndexAdapter implements IndexHashService {

  private final HashIndexProvider hashIndexProvider;
  private final HashFunction hashFunction;

  public CompositeHashIndexAdapter(HashIndexProvider hashIndexProvider, HashFunction hashFunction) {
    this.hashIndexProvider = hashIndexProvider;
    this.hashFunction = hashFunction;
  }

  @Override
  public Map<String, String> generateCompositeIndexes(Map<String, String> attributes) {
    Map<String, String> result = new HashMap<>();

    for (List<String> compositeIndex : hashIndexProvider.getHashIndexes()) {
      String concatenated = concatenateValues(compositeIndex, attributes);
      if (concatenated != null) {
        String plainKey = String.join("_", compositeIndex);
        String hashedKey = hashFunction.hash(plainKey);
        result.put(hashedKey, hashFunction.hash(concatenated));
      }
    }

    return result;
  }

  /**
   * Concatenates values for all fields in {@code compositeIndex} from the provided attributes.
   *
   * @return the concatenated string, or {@code null} if any field is missing
   */
  private String concatenateValues(List<String> compositeIndex, Map<String, String> attributes) {
    StringBuilder sb = new StringBuilder();
    for (String field : compositeIndex) {
      String value = attributes.get(field);
      if (value == null) {
        return null;
      }
      sb.append(value.trim().toLowerCase(Locale.ROOT));
    }
    return sb.toString();
  }
}

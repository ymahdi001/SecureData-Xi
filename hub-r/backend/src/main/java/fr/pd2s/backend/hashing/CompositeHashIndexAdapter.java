package fr.pd2s.backend.hashing;

import fr.pd2s.backend.config.HashIndexConfig;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * Computes composite hashed indexes from clear-text query attributes on the R side.
 *
 * <p>For each composite index defined in {@link HashIndexConfig}:
 *
 * <ol>
 *   <li>Verify that all constituent fields are present in the provided attributes map.
 *   <li>Concatenate the field values in the order defined by the index.
 *   <li>Apply SHA-256 hashing to the concatenated value.
 *   <li>Store the result with a composite key derived by joining field names with {@code _}.
 * </ol>
 *
 * <p>The resulting map is identical in structure and value to the indexes stored by Xi nodes,
 * allowing secure search without transmitting any original content.
 */
@Service
@RequiredArgsConstructor
public class CompositeHashIndexAdapter implements IndexHashService {

  private final HashIndexConfig hashIndexConfig;
  private final HashFunction hashFunction;

  /**
   * {@inheritDoc}
   *
   * <p>Only composite indexes for which <em>all</em> constituent fields exist in {@code
   * queryAttributes} will produce an entry. Partial matches are ignored.
   */
  @Override
  public Map<String, String> generateCompositeIndexes(Map<String, String> queryAttributes) {
    Map<String, String> result = new HashMap<>();

    for (List<String> compositeIndex : hashIndexConfig.getHashIndexes()) {
      String concatenated = concatenateValues(compositeIndex, queryAttributes);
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
      sb.append(value);
    }
    return sb.toString();
  }
}

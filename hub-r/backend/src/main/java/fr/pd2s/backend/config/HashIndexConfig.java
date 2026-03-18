package fr.pd2s.backend.config;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Loads the composite hash-index configuration from {@code hash-index-config.properties}.
 *
 * <p>Must mirror the configuration used by Xi nodes so that R can compute the exact same index
 * hashes for a given set of query attributes.
 *
 * <ul>
 *   <li>{@code hash-index.fields} – all supported attribute field names
 *   <li>{@code hash-index.hash-indexes[N]} – each composite index (comma-separated field names)
 * </ul>
 */
@Data
@ConfigurationProperties(prefix = "hash-index")
public class HashIndexConfig implements fr.pd2s.shared.hashing.HashIndexProvider {

  /** Supported attribute field names. Example: {@code firstname, lastname, email, city} */
  private List<String> fields;

  /** Composite index definitions. Example: {@code [[firstname, lastname], [email, city]]} */
  private List<List<String>> hashIndexes;

  /** Display labels aligned by index with {@code fields}. Example: labels[0] -> fields[0]. */
  private List<String> labels;

  public List<String> getFields() {
    return fields == null ? List.of() : List.copyOf(fields);
  }

  public void setFields(List<String> fields) {
    this.fields = fields == null ? new ArrayList<>() : new ArrayList<>(fields);
  }

  public List<List<String>> getHashIndexes() {
    if (hashIndexes == null) return List.of();
    List<List<String>> copy = new ArrayList<>();
    for (List<String> sublist : hashIndexes) {
      copy.add(List.copyOf(sublist));
    }
    return Collections.unmodifiableList(copy);
  }

  public void setHashIndexes(List<List<String>> hashIndexes) {
    List<List<String>> copy = new ArrayList<>();
    if (hashIndexes != null) {
      for (List<String> sublist : hashIndexes) {
        copy.add(List.copyOf(sublist));
      }
    }
    this.hashIndexes = copy;
  }

  public List<String> getLabels() {
    return labels == null ? List.of() : List.copyOf(labels);
  }

  public void setLabels(List<String> labels) {
    this.labels = labels == null ? new ArrayList<>() : new ArrayList<>(labels);
  }
}

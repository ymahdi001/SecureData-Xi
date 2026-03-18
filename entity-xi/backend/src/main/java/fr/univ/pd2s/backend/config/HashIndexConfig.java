package fr.univ.pd2s.backend.config;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.PropertySource;

@Data
@PropertySource("classpath:hash-index-config.properties")
@ConfigurationProperties(prefix = "hash-index")
/* Loads and stores the JSON file structure and fields to hash from a config file.
 * The file can be found in ressources/hash-index-config.properties
 */
public class HashIndexConfig implements fr.pd2s.shared.hashing.HashIndexProvider {
  /** List of all supported fields in payloads. Example: firstname, lastname, email, city */
  private List<String> fields; // map "fields" of YAML

  /** List of composite indexes. Example: [ [firstname, lastname], [email, city] ] */
  private List<List<String>> hashIndexes; // map "hashIndexes" of YAML

  /** Display labels aligned by index with fields (labels[i] -> fields[i]). */
  private List<String> labels;

  // Override getter/setter to avoid EI_EXPOSE_REP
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

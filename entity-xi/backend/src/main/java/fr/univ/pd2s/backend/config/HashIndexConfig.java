package fr.univ.pd2s.backend.config;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "hash-index")
public class HashIndexConfig {
  /** List of all supported fields in payloads. Example: firstname, lastname, email, city */
  private List<String> fields; // map "fields" of YAML

  /** List of composite indexes. Example: [ [firstname, lastname], [email, city] ] */
  private List<List<String>> hashIndexes; // map "hashIndexes" of YAML

  // Override getter/setter to avoid EI_EXPOSE_REP
  public List<String> getFields() {
    return List.copyOf(fields);
  }

  public void setFields(List<String> fields) {
    this.fields = fields == null ? new ArrayList<>() : new ArrayList<>(fields);
  }

  public List<List<String>> getHashIndexes() {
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
}

package fr.univ.pd2s.backend.config;

import java.util.ArrayList;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "hash-index")
public class HashIndexConfig {
  private List<String> fields; // map "fields" of YAML
  private List<List<String>> hashIndexes; // map "hashIndexes" of YAML

  public List<String> getFields() {
    return fields == null ? List.of() : List.copyOf(fields);
  }

  public void setFields(List<String> fields) {
    this.fields = fields == null ? new ArrayList<>() : new ArrayList<>(fields);
  }

  public List<List<String>> getHashIndexes() {
    if (hashIndexes == null) {
      return List.of();
    }
    return hashIndexes.stream().map(List::copyOf).toList();
  }

  public void setHashIndexes(List<List<String>> hashIndexes) {
    if (hashIndexes == null) {
      this.hashIndexes = new ArrayList<>();
      return;
    }
    this.hashIndexes =
        hashIndexes.stream()
            .map(item -> item == null ? List.<String>of() : new ArrayList<>(item))
            .toList();
  }
}

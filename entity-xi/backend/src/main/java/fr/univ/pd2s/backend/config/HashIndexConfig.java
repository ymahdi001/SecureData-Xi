package fr.univ.pd2s.backend.config;

import java.util.List;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "hash-index")
public class HashIndexConfig {
  /** List of all supported fields in payloads. Example: firstname, lastname, email, city */
  private List<String> fields; // map "fields" of YAML

  /** List of composite indexes. Example: [ [firstname, lastname], [email, city] ] */
  private List<List<String>> hashIndexes; // map "hashIndexes" of YAML
}

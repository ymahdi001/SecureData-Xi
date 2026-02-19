package fr.univ.pd2s.backend.config;

import java.util.List;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.PropertySource;

@Data
@PropertySource("classpath:hash-index-config.properties")
@ConfigurationProperties(prefix = "hash-index")
public class HashIndexConfig {
  private List<String> fields; // map "fields" of YAML
  private List<List<String>> hashIndexes; // map "hashIndexes" of YAML
}

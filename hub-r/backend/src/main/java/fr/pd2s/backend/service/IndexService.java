package fr.pd2s.backend.service;

import fr.pd2s.backend.config.HashIndexConfig;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class IndexService {
  private final HashIndexConfig hashIndexConfig;

  public List<String> getHashIndexes() {
    return hashIndexConfig.getFields();
  }

  public List<String> getHashIndexLabels() {
    return hashIndexConfig.getLabels();
  }

  public List<List<String>> getHashIndexGroups() {
    return hashIndexConfig.getHashIndexes();
  }
}

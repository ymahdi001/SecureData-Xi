package fr.univ.pd2s.backend.common;

import fr.univ.pd2s.backend.config.HashIndexConfig;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CompositeHashIndexAdapter implements IndexHashService {
  private final HashIndexConfig hashIndexConfig;
  private final HashFunction hashFunction;

  @Override
  public Map<String, String> generateCompositeIndexes(Map<String, String> attributes) {
    return Map.of(); // TODO
  }
}

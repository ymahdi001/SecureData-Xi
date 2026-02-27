package fr.pd2s.backend.hashing;

import fr.pd2s.backend.config.HashIndexConfig;
import org.springframework.stereotype.Service;

/**
 * Spring-managed composite hash-index adapter for Hub-R.
 *
 * <p>Extends the shared {@code CompositeHashIndexAdapter} from {@code shared-hashing} and exposes
 * it as a Spring {@link Service}. All hashing logic lives in the shared module to avoid duplication
 * with entity-Xi.
 */
@Service
public class CompositeHashIndexAdapter extends fr.pd2s.shared.hashing.CompositeHashIndexAdapter
    implements IndexHashService {

  public CompositeHashIndexAdapter(HashIndexConfig config, HashFunction hashFunction) {
    super(config, hashFunction);
  }
}

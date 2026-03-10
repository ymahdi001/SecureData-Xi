package fr.univ.pd2s.backend.common;

import org.springframework.stereotype.Component;

/**
 * Spring-managed adapter for {@link fr.pd2s.shared.hashing.DataChecksumAdapter}.
 *
 * <p>Extends the shared {@code DataChecksumAdapter} from {@code shared-hashing} and exposes it as a
 * Spring bean.
 */
@Component
public class DataChecksumAdapter extends fr.pd2s.shared.hashing.DataChecksumAdapter
    implements DataChecksumService {

  // All logic is inherited from fr.pd2s.shared.hashing.DataChecksumAdapter.
  // The @Component annotation makes this available for dependency injection throughout the Xi
  // backend.
}

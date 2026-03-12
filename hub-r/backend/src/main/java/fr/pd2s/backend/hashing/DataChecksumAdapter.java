package fr.pd2s.backend.hashing;

import org.springframework.stereotype.Component;

/**
 * Spring-managed adapter for {@link fr.pd2s.shared.hashing.DataChecksumAdapter}.
 *
 * <p>Extends the shared {@code DataChecksumAdapter} from {@code shared-hashing} and exposes it as a
 * Spring bean for data integrity verification in Hub-R.
 */
@Component
public class DataChecksumAdapter extends fr.pd2s.shared.hashing.DataChecksumAdapter
    implements DataChecksumService {

  // All logic is inherited from fr.pd2s.shared.hashing.DataChecksumAdapter.
  // The @Component annotation makes this available for dependency injection throughout the Hub-R
  // backend.
}

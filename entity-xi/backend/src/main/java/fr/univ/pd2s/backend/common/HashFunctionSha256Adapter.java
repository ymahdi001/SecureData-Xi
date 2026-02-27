package fr.univ.pd2s.backend.common;

import org.springframework.stereotype.Component;

/**
 * Spring-managed SHA-256 adapter.
 *
 * <p>Extends the shared {@code HashFunctionSha256Adapter} from {@code shared-hashing} and exposes
 * it as a Spring {@link Component} so it can be injected throughout this module.
 */
@Component
public class HashFunctionSha256Adapter extends fr.pd2s.shared.hashing.HashFunctionSha256Adapter
    implements HashFunction {

  // All logic is inherited from fr.pd2s.shared.hashing.HashFunctionSha256Adapter.
}

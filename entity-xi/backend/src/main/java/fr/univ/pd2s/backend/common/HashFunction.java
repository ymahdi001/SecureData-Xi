package fr.univ.pd2s.backend.common;

/**
 * Project-local alias for {@link fr.pd2s.shared.hashing.HashFunction}.
 *
 * <p>Extending the shared interface ensures type compatibility between project beans and the shared
 * library without changing any existing import in this module.
 */
public interface HashFunction extends fr.pd2s.shared.hashing.HashFunction {}

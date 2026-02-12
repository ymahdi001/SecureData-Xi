package fr.univ.pd2s.backend.model;

import java.util.List;
import java.util.Map;

/**
 * Request DTO for encrypting a batch of JSON payloads.
 *
 * <p>Each item in {@code listNonEncryptedData} is a map of attribute names to their string values.
 * A {@code tag} can be associated with the batch to identify or group datasets.
 *
 * <p>Indexes for each payload are generated automatically based on the system's {@link
 * fr.univ.pd2s.backend.config.HashIndexConfig}.
 */
public record EncryptionBatchRequest(List<Map<String, String>> listNonEncryptedData, String tag) {}

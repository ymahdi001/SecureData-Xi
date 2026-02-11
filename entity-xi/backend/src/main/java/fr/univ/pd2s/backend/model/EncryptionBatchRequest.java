package fr.univ.pd2s.backend.model;

import java.util.List;
import java.util.Map;

/**
 * Request DTO for encrypting a batch of payloads. Each item in the list is a map of attribute names
 * to their string values. Indexes are generated automatically based on HashIndexConfig.
 */
public record EncryptionBatchRequest(List<Map<String, String>> listNonEncryptedData, String tag) {}

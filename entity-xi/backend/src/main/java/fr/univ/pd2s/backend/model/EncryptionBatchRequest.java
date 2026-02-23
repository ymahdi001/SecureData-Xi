package fr.univ.pd2s.backend.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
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
public record EncryptionBatchRequest(
    @NotEmpty(message = "{encryption.list.notEmpty}")
        List<
                @NotEmpty(message = "{encryption.map.notEmpty}") Map<
                    @NotBlank(message = "{encryption.map.key.notBlank}") String,
                    @NotBlank(message = "{encryption.map.value.notBlank}") String>>
            listNonEncryptedData,
    @NotBlank(message = "{encryption.tag.notBlank}") String tag) {

  public EncryptionBatchRequest {
    // Defensive copy to avoid EI_EXPOSE_REP
    listNonEncryptedData = List.copyOf(listNonEncryptedData);
  }
}

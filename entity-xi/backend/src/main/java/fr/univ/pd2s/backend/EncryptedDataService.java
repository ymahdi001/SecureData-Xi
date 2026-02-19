package fr.univ.pd2s.backend;

import fr.univ.pd2s.backend.model.EncryptedData;
import java.util.List;
import java.util.Map;

public interface EncryptedDataService {

  /**
   * Encrypts business data, generates hash indexes, and persists the encrypted data.
   *
   * @param clearPayload Clear JSON or business data to encrypt
   * @param attributes Clear attributes used to generate hash indexes (e.g. firstname, lastname,
   *     email, city)
   * @param tag Functional tag (e.g. list8-2025)
   * @return Persisted encrypted data
   */
  EncryptedData encryptAndStore(String clearPayload, Map<String, String> attributes, String tag);

  /**
   * Searches encrypted data by a single hash index.
   *
   * @param hashKey Hash key (e.g. h_firstname_lastname)
   * @param hashValue Hash value
   * @return List of matching encrypted data
   */
  List<EncryptedData> searchByHash(String hashKey, String hashValue);

  /**
   * Searches encrypted data by multiple hash indexes.
   *
   * @param hashes Map of composite hash indexes (key -> value)
   * @return List of matching encrypted data
   */
  List<EncryptedData> searchByHashes(Map<String, String> hashes);

  /**
   * Deletes encrypted data by hash (document ID).
   *
   * @param hash The unique identifier of the document to delete
   * @return true if deleted, false if not found
   */
  boolean deleteByHash(String hash);
}

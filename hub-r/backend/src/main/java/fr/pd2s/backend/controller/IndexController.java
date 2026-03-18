package fr.pd2s.backend.controller;

import fr.pd2s.backend.config.ApiEndpoints;
import fr.pd2s.backend.service.IndexService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/**
 * REST controller for handling index-related requests.
 *
 * <p>Provides endpoints to retrieve hashed indexes stored in the system, which can be used for
 * search queries or other operations that require knowledge of existing indexes.
 */
@RestController
@RequiredArgsConstructor
public class IndexController {
  private final IndexService indexService;

  /**
   * GET /hash-indexes - Retrieves the list of hashed indexes currently stored in the system.
   *
   * @return List of index field names or NOT_FOUND if no indexes are available
   */
  @GetMapping(ApiEndpoints.HASH_INDEXES)
  public List<String> getHashIndexes() {
    List<String> hashIndexes = indexService.getHashIndexes();
    if (hashIndexes == null || hashIndexes.isEmpty()) {
      throw new ResponseStatusException(
          HttpStatus.NOT_FOUND, "No indexes found in the system to search on.");
    }
    return hashIndexes;
  }

  /**
   * GET /hash-index-labels - Retrieves display labels for each searchable field.
   *
   * @return labels ordered by index, where labels[i] corresponds to fields[i]
   */
  @GetMapping(ApiEndpoints.HASH_INDEX_LABELS)
  public List<String> getHashIndexLabels() {
    return indexService.getHashIndexLabels();
  }

  /**
   * GET /hash-index-groups - Retrieves dynamic search groups from hash-indexes config.
   *
   * @return list of field groups used for building one search block per configured index group
   */
  @GetMapping(ApiEndpoints.HASH_INDEX_GROUPS)
  public List<List<String>> getHashIndexGroups() {
    List<List<String>> groups = indexService.getHashIndexGroups();
    if (groups == null || groups.isEmpty()) {
      throw new ResponseStatusException(
          HttpStatus.NOT_FOUND, "No index groups found in the system to search on.");
    }
    return groups;
  }
}

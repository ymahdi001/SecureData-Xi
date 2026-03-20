package fr.pd2s.backend.controller;

import fr.pd2s.backend.config.ApiEndpoints;
import fr.pd2s.backend.service.IndexService;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(
    name = "Index Management",
    description = "Endpoints for retrieving and managing hashed indexes")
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
}

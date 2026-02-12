package fr.pd2s.backend.controller;

import fr.pd2s.backend.model.DecryptedDataResponse;
import fr.pd2s.backend.service.DecryptionService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Hub R REST controller.
 *
 * <p>Receives search requests from the client, queries Xi nodes, decrypts the retrieved payloads,
 * and returns decrypted JSON responses.
 */
@RestController
@RequestMapping("/hubr")
@RequiredArgsConstructor
public class HubRController {
  /** Service to decrypt AES keys and payloads */
  private final DecryptionService decryptionService;

  @GetMapping("/search") // TODO à modifer
  public List<DecryptedDataResponse> search(@RequestParam List<String> indexHash) {

    return null; // TODO
  }
}

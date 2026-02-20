package fr.univ.pd2s.backend.controller;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import fr.univ.pd2s.backend.EncryptedDataService;
import fr.univ.pd2s.backend.model.DeletionResponse;
import java.util.Objects;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/data")
public final class EncryptedDataController {

  @SuppressFBWarnings(
      value = "EI_EXPOSE_REP2",
      justification = "Spring injects service bean; storing the reference is required for controller behavior")
  private final EncryptedDataService encryptedDataService;

  public EncryptedDataController(EncryptedDataService encryptedDataService) {
    this.encryptedDataService = Objects.requireNonNull(encryptedDataService);
  }

  /**
   * DELETE /data/{hash} - Supprime définitivement les données associées à un hash. Endpoint RGPD
   * pour la suppression physique des données.
   *
   * @param hash L'identifiant unique du document à supprimer
   * @return Réponse de confirmation de suppression
   */
  @DeleteMapping("/{hash}")
  public ResponseEntity<DeletionResponse> deleteData(@PathVariable String hash) {
    boolean deleted = encryptedDataService.deleteByHash(hash);

    if (deleted) {
      DeletionResponse response =
          DeletionResponse.builder().deleted(true).message("Data successfully deleted").build();
      return ResponseEntity.ok(response);
    } else {
      DeletionResponse response =
          DeletionResponse.builder()
              .deleted(false)
              .message("No data found with the specified hash")
              .build();
      return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }
  }
}

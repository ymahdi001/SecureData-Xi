package fr.univ.pd2s.backend.controller;

import fr.univ.pd2s.backend.EncryptedDataService;
import fr.univ.pd2s.backend.model.DeletionResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/data")
public class EncryptedDataController {

  private final EncryptedDataService encryptedDataService;

  public EncryptedDataController(EncryptedDataService encryptedDataService) {
    this.encryptedDataService = encryptedDataService;
  }

  /**
   * DELETE /data/{hash} - Supprime définitivement les données associées à un hash.
   * Endpoint RGPD pour la suppression physique des données.
   *
   * @param hash L'identifiant unique du document à supprimer
   * @return Réponse de confirmation de suppression
   */
  @DeleteMapping("/{hash}")
  public ResponseEntity<DeletionResponse> deleteData(@PathVariable String hash) {
    boolean deleted = encryptedDataService.deleteByHash(hash);

    if (deleted) {
      DeletionResponse response = DeletionResponse.builder()
          .deleted(true)
          .message("Data successfully deleted")
          .build();
      return ResponseEntity.ok(response);
    } else {
      DeletionResponse response = DeletionResponse.builder()
          .deleted(false)
          .message("No data found with the specified hash")
          .build();
      return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }
  }
}

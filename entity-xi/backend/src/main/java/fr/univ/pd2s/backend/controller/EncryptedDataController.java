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
   * DELETE /data/tag/{tag} - Supprime définitivement toutes les données associées à un tag.
   * Endpoint RGPD pour la suppression physique des données par tag.
   *
   * @param tag Le tag identifiant le groupe de données à supprimer
   * @return Réponse de confirmation de suppression
   */
  @DeleteMapping("/tag/{tag}")
  public ResponseEntity<DeletionResponse> deleteDataByTag(@PathVariable String tag) {
    long deletedCount = encryptedDataService.deleteByTag(tag);

    if (deletedCount > 0) {
      DeletionResponse response = DeletionResponse.builder()
          .deleted(true)
          .message(String.format("Successfully deleted %d data entries with tag: %s", deletedCount, tag))
          .build();
      return ResponseEntity.ok(response);
    } else {
      DeletionResponse response = DeletionResponse.builder()
          .deleted(false)
          .message("No data found with the specified tag")
          .build();
      return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }
  }
}

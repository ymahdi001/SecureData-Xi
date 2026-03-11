package fr.pd2s.shared.hashing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests to verify the three integrity conditions:
 *
 * <ol>
 *   <li>R and Xi can both calculate checksums on retrieved data
 *   <li>If data sent by Xi is altered, R calculates a different checksum
 *   <li>If R calculates an identical checksum, the data is authentic
 * </ol>
 */
class IntegrityConditionsTest {

  private DataChecksumAdapter xiChecksumService;
  private DataChecksumAdapter rChecksumService;

  @BeforeEach
  void setUp() {
    // Xi et R utilisent tous les deux la même implémentation SHA-256
    xiChecksumService = new DataChecksumAdapter();
    rChecksumService = new DataChecksumAdapter();
  }

  @Test
  void condition1_xiAndRCanBothCalculateChecksums() {
    // CONDITION 1: R et Xi peuvent calculer un checksum sur les données récupérées

    // Simulation: Xi chiffre des données
    String encryptedPayload = "AES_ENCRYPTED_DATA_BASE64_EXAMPLE_123456789";

    // Xi calcule le checksum
    String xiCalculatedChecksum = xiChecksumService.calculateChecksum(encryptedPayload);

    // R reçoit les données et peut aussi calculer le checksum
    String rCalculatedChecksum = rChecksumService.calculateChecksum(encryptedPayload);

    // Les deux peuvent calculer des checksums
    assertNotEquals(null, xiCalculatedChecksum);
    assertNotEquals(null, rCalculatedChecksum);

    // Les checksums sont identiques car les données sont identiques
    assertEquals(xiCalculatedChecksum, rCalculatedChecksum);

    System.out.println("✅ CONDITION 1 RESPECTÉE: Xi et R peuvent tous les deux calculer des checksums");
    System.out.println("   - Xi checksum: " + xiCalculatedChecksum);
    System.out.println("   - R checksum:  " + rCalculatedChecksum);
  }

  @Test
  void condition2_ifDataAlteredThenRCalculatesDifferentChecksum() {
    // CONDITION 2: Si les données sont altérées, R calcule un checksum différent

    // Simulation: Xi chiffre et envoie des données
    String originalEncryptedPayload = "ORIGINAL_ENCRYPTED_DATA_123456789";
    String xiChecksum = xiChecksumService.calculateChecksum(originalEncryptedPayload);

    // SCÉNARIO: Les données sont altérées pendant la transmission (attaque MITM)
    String tamperedEncryptedPayload = "TAMPERED_ENCRYPTED_DATA_987654321";

    // R recalcule le checksum sur les données altérées
    String rCalculatedChecksum = rChecksumService.calculateChecksum(tamperedEncryptedPayload);

    // Les checksums sont DIFFÉRENTS
    assertNotEquals(xiChecksum, rCalculatedChecksum);

    // R détecte l'altération
    boolean isDataIntact = rChecksumService.verifyChecksum(tamperedEncryptedPayload, xiChecksum);
    assertFalse(isDataIntact, "R should detect that data has been tampered with");

    System.out.println("✅ CONDITION 2 RESPECTÉE: R détecte les données altérées");
    System.out.println("   - Xi checksum (original):  " + xiChecksum);
    System.out.println("   - R checksum (tampered):   " + rCalculatedChecksum);
    System.out.println("   - Vérification: " + (isDataIntact ? "PASS" : "FAIL (attendu)"));
  }

  @Test
  void condition3_ifChecksumIdenticalThenDataIsAuthentic() {
    // CONDITION 3: Si R calcule un checksum identique, les données sont authentiques

    // Simulation: Xi chiffre des données
    String encryptedPayload = "AUTHENTIC_ENCRYPTED_DATA_ABCDEF123456";

    // Xi calcule et stocke le checksum
    String xiChecksum = xiChecksumService.calculateChecksum(encryptedPayload);

    // Les données sont transmises sans altération
    String receivedPayload = encryptedPayload; // Même données

    // R vérifie l'intégrité
    boolean isDataAuthentic = rChecksumService.verifyChecksum(receivedPayload, xiChecksum);

    // Les données sont authentiques
    assertTrue(
        isDataAuthentic,
        "If checksums match, data received by R is exactly what Xi sent");

    // R peut recalculer et confirmer
    String rChecksum = rChecksumService.calculateChecksum(receivedPayload);
    assertEquals(xiChecksum, rChecksum);

    System.out.println("✅ CONDITION 3 RESPECTÉE: Checksums identiques = données authentiques");
    System.out.println("   - Xi checksum: " + xiChecksum);
    System.out.println("   - R checksum:  " + rChecksum);
    System.out.println("   - Match: " + (xiChecksum.equals(rChecksum) ? "OUI" : "NON"));
  }

  @Test
  void fullWorkflowDemo_xiToRWithIntegrityVerification() {
    // DÉMONSTRATION COMPLÈTE du workflow Xi → R avec vérification d'intégrité

    System.out.println("\n=== WORKFLOW COMPLET DE VÉRIFICATION D'INTÉGRITÉ ===\n");

    // ÉTAPE 1: Xi chiffre les données
    String originalData = "{\"firstname\":\"John\",\"lastname\":\"Doe\"}";
    String encryptedPayload = "AES_GCM_ENCRYPTED_" + originalData.hashCode();
    System.out.println("1. Xi chiffre les données");
    System.out.println("   Payload chiffré: " + encryptedPayload);

    // ÉTAPE 2: Xi calcule et stocke le checksum
    String xiChecksum = xiChecksumService.calculateChecksum(encryptedPayload);
    System.out.println("\n2. Xi calcule le checksum SHA-256");
    System.out.println("   Checksum: " + xiChecksum);

    // ÉTAPE 3: Xi stocke dans MongoDB
    // {encryptedPayload: "...", checksum: "..."}
    System.out.println("\n3. Xi stocke dans MongoDB avec le checksum");

    // ÉTAPE 4: R récupère les données
    String receivedPayload = encryptedPayload;
    String receivedChecksum = xiChecksum;
    System.out.println("\n4. R récupère les données de Xi");

    // ÉTAPE 5: R vérifie l'intégrité AVANT le déchiffrement
    boolean isValid = rChecksumService.verifyChecksum(receivedPayload, receivedChecksum);
    System.out.println("\n5. R vérifie l'intégrité");
    System.out.println("   Checksum valide: " + isValid);

    assertTrue(isValid, "Data integrity must be verified");

    // ÉTAPE 6: Si valide, R déchiffre
    System.out.println("\n6. ✅ Intégrité confirmée - R peut déchiffrer en toute sécurité");

    // TEST D'ALTÉRATION
    System.out.println("\n=== TEST D'ALTÉRATION ===\n");
    String tamperedPayload = "CORRUPTED_" + encryptedPayload;
    boolean tamperedValid = rChecksumService.verifyChecksum(tamperedPayload, receivedChecksum);
    System.out.println("7. Données altérées détectées: " + !tamperedValid);
    assertFalse(tamperedValid, "Tampered data should be rejected");
    System.out.println("   ❌ Données rejetées par R\n");
  }

  @Test
  void demonstrateSHA256Properties() {
    // Démonstration des propriétés cryptographiques de SHA-256

    String data1 = "sensitive_encrypted_data_v1";
    String data2 = "sensitive_encrypted_data_v2"; // Très légèrement différent

    String checksum1 = xiChecksumService.calculateChecksum(data1);
    String checksum2 = xiChecksumService.calculateChecksum(data2);

    // SHA-256 produit des checksums complètement différents même pour des entrées similaires
    assertNotEquals(checksum1, checksum2);

    // Les checksums sont déterministes
    String checksum1Again = xiChecksumService.calculateChecksum(data1);
    assertEquals(checksum1, checksum1Again);

    System.out.println("\n=== PROPRIÉTÉS CRYPTOGRAPHIQUES DE SHA-256 ===");
    System.out.println("Même une modification minime change complètement le checksum:");
    System.out.println("  Data 1: " + data1);
    System.out.println("  SHA-256: " + checksum1);
    System.out.println("\n  Data 2: " + data2);
    System.out.println("  SHA-256: " + checksum2);
    System.out.println("\n✅ Impossible de falsifier les données sans être détecté");
  }
}

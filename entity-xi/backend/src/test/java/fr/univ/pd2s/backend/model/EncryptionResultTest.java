package fr.univ.pd2s.backend.model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class EncryptionResultTest {

  @Test
  void testConstructorAndGetters() {
    String payload = "encryptedPayload";
    String ks = "encryptedKs";
    String iv = "iv123";

    EncryptionResult result = new EncryptionResult(payload, ks, iv);

    assertEquals(payload, result.encryptedPayload());
    assertEquals(ks, result.encryptedKs());
    assertEquals(iv, result.iv());
  }
}

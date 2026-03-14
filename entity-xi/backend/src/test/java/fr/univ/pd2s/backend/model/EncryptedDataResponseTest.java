package fr.univ.pd2s.backend.model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class EncryptedDataResponseTest {

  @Test
  void testConstructorAndGetters() {
    String id = "id1";
    String payload = "encryptedPayload";
    String ks = "encryptedKs";
    String iv = "iv123";
    String tag = "tag123";

    EncryptedDataResponse response = new EncryptedDataResponse(id, payload, ks, iv, tag);

    assertEquals(payload, response.encryptedPayload());
    assertEquals(ks, response.encryptedKs());
    assertEquals(iv, response.iv());
    assertEquals(tag, response.tag());
  }
}

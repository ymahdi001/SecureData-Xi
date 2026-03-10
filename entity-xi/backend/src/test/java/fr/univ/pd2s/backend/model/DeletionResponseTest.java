package fr.univ.pd2s.backend.model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class DeletionResponseTest {

  @Test
  void testBuilderAndGetters() {
    // Create an instance using the builder
    DeletionResponse response =
        DeletionResponse.builder().deleted(true).message("Item successfully deleted").build();

    // Check that values are set correctly
    assertTrue(response.isDeleted(), "Deleted should be true");
    assertEquals("Item successfully deleted", response.getMessage());
  }

  @Test
  void testSetters() {
    // Create an empty instance
    DeletionResponse response = new DeletionResponse();

    // Set values
    response.setDeleted(false);
    response.setMessage("Deletion failed");

    // Check values
    assertFalse(response.isDeleted(), "Deleted should be false");
    assertEquals("Deletion failed", response.getMessage());
  }
}

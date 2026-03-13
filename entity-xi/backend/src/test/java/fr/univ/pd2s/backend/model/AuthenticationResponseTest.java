package fr.univ.pd2s.backend.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class AuthenticationResponseTest {

  @Test
  void whenValidToken_thenCanRetrieveToken() {
    String token = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9";
    AuthenticationResponse response = new AuthenticationResponse(token);

    // Verify that the token passed to the constructor can be retrieved correctly
    assertEquals(token, response.token());
  }
}

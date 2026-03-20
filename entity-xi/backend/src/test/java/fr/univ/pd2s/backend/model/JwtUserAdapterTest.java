package fr.univ.pd2s.backend.model;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import fr.univ.pd2s.common_auth.model.JwtUser;
import org.junit.jupiter.api.Test;

class JwtUserAdapterTest {

  @Test
  void testJwtUserAdapter() {
    // Arrange: create a sample User
    User user = new User();
    user.setId("123");
    user.setUsername("testuser");

    // Act: adapt User to JwtUser
    JwtUser jwtUser = new JwtUserAdapter(user);

    // Assert
    assertEquals("123", jwtUser.getId());
    assertEquals("testuser", jwtUser.getUsername());
    assertArrayEquals(new String[] {"USER"}, jwtUser.getRoles());
  }
}

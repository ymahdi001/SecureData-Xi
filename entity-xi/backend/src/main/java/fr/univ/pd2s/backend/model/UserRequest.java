package fr.univ.pd2s.backend.model;

import fr.univ.pd2s.backend.utils.Role;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserRequest(
    @NotBlank(message = "{user.username.notEmpty}") String username,
    @NotBlank(message = "{user.password.notEmpty}") @Size(min = 6, message = "{user.password.size}")
        String password,
    Role role) {

  public UserRequest(String username, String password) {
    this(username, password, Role.USER);
  }
}
